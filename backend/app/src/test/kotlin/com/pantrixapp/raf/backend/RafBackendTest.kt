package com.pantrixapp.raf.backend

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.options
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The server beside DummyJSON's own answers of 2026-12-30, in `dummyjson/`: what the app reads from the one it reads
 * from the other.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RafBackendTest
    @Autowired
    constructor(private val mvc: MockMvc, private val mapper: JsonMapper) {
        private fun ask(
            path: String,
            language: String? = null,
            vararg words: String,
            status: Int = 200
        ): JsonNode {
            val answer = mvc.get(path, *words) { if (language != null) header(HttpHeaders.ACCEPT_LANGUAGE, language) }
                .andExpect { status { isEqualTo(status) } }
                .andReturn()
            return mapper.readTree(answer.response.contentAsByteArray)
        }

        private fun tellCart(id: Int, body: String, status: Int = 200): JsonNode {
            val answer = mvc.put("/carts/$id") {
                contentType = MediaType.APPLICATION_JSON
                content = body
            }.andExpect { status { isEqualTo(status) } }.andReturn()
            return mapper.readTree(answer.response.contentAsByteArray)
        }

        private fun send(path: String, body: String, status: Int): JsonNode {
            val answer = mvc.post(path) {
                contentType = MediaType.APPLICATION_JSON
                content = body
            }.andExpect { status { isEqualTo(status) } }.andReturn()
            return mapper.readTree(answer.response.contentAsByteArray)
        }

        private fun dummyJson(name: String): JsonNode =
            mapper.readTree(ClassPathResource("dummyjson/$name.json").inputStream)

        private fun ids(page: JsonNode): List<Int> = page["products"].values().map { it["id"].asInt() }

        @Test
        fun `a product is DummyJSON's own, but for what the shop calls it`() {
            val ours = ask("/products/47").without("title", "description")
            assertEquals(dummyJson("product-47").without("title", "description"), ours)
        }

        @Test
        fun `a shelf has the fields that are asked for, and the product's number`() {
            val ours = ask("/products/category/home-decoration?limit=0&select=category,price,rating,stock,images")
            assertEquals(dummyJson("category-page"), ours)
        }

        @Test
        fun `a cart is answered as DummyJSON answers it, and is not kept`() {
            val asked = """{"merge":false,"products":[{"id":47,"quantity":2},{"id":71,"quantity":1}]}"""
            val titles = { cart: JsonNode -> cart.apply { this["products"].forEach { it.without("title") } } }
            assertEquals(titles(dummyJson("cart")), titles(tellCart(1, asked)))
            assertEquals(0, tellCart(1, "{}")["totalQuantity"].asInt())
        }

        @Test
        fun `an order is answered as DummyJSON answers it`() {
            val lines = """[{"id":47,"quantity":2},{"id":49,"quantity":1}]"""
            val titles = { cart: JsonNode -> cart.apply { this["products"].forEach { it.without("title") } } }
            val asked = """{"userId":1,"products":$lines}"""
            assertEquals(titles(dummyJson("order")), titles(send("/carts/add", asked, status = 201)))

            fun refused(body: String, status: Int = 400) = send("/carts/add", body, status)["message"].asString()
            assertEquals("User id is required", refused("""{"products":$lines}"""))
            assertEquals("Invalid user id 'x'", refused("""{"userId":"x","products":$lines}"""))
            assertEquals("products can not be empty", refused("""{"userId":1}"""))
            assertEquals("User with id '999' not found", refused("""{"userId":999,"products":$lines}""", 404))
        }

        private val samples = """{"id":1,"username":"emilys","email":"emily.johnson@x.dummyjson.com","firstName":"Emily",
            "lastName":"Johnson","gender":"female","image":"https://dummyjson.com/icon/emilys/128"}"""

        /** Comes in as the first customer, as the app does: with the password the server gives with the account. */
        private fun signedIn(minutes: Int = 60): JsonNode {
            val account = ask("/users/1?select=username,password").without("id") as ObjectNode
            return send("/auth/login", account.put("expiresInMins", minutes).toString(), status = 200)
        }

        private fun me(key: String?, status: Int): JsonNode {
            val answer = mvc.get("/auth/me") { if (key != null) header(HttpHeaders.AUTHORIZATION, "Bearer $key") }
                .andExpect { status { isEqualTo(status) } }
                .andReturn()
            return mapper.readTree(answer.response.contentAsByteArray)
        }

        @Test
        fun `whoever has a customer's password is in, and is known by the key`() {
            val answer = signedIn()
            val key = answer["accessToken"].asString()
            assertEquals(3, key.split('.').size, "a JSON web token, as DummyJSON's")
            assertEquals(mapper.readTree(samples), me(key, status = 200), "with no password in it")
            assertEquals(mapper.readTree(samples), answer.without("accessToken", "refreshToken"))
        }

        @Test
        fun `a key is renewed with the other one, and each opens its own door alone`() {
            val first = signedIn()
            val refresh = first["refreshToken"].asString()
            val next = send("/auth/refresh", """{"refreshToken":"$refresh","expiresInMins":60}""", status = 200)
            assertEquals(1, me(next["accessToken"].asString(), status = 200)["id"].asInt())
            me(refresh, status = 401)
            val access = first["accessToken"].asString()
            assertEquals(
                "Invalid refresh token",
                send("/auth/refresh", """{"refreshToken":"$access"}""", status = 403)["message"].asString()
            )
        }

        @Test
        fun `who may not come in is told so in DummyJSON's words`() {
            fun refused(path: String, body: String, status: Int) = send(path, body, status)["message"].asString()
            val nobody = """{"username":"emilys","password":"a guess"}"""
            assertEquals("Invalid credentials", refused("/auth/login", nobody, 400))
            assertEquals("Username and password required", refused("/auth/login", "{}", 400))
            assertEquals("Refresh token required", refused("/auth/refresh", "{}", 401))
            assertEquals("Invalid refresh token", refused("/auth/refresh", """{"refreshToken":"x"}""", 403))
            assertEquals("Access Token is required", me(null, status = 401)["message"].asString())
            listOf("x", "a.b.c", "").forEach { me(it, status = 401) }
            assertEquals("User with id '9999' not found", ask("/users/9999", status = 404)["message"].asString())
            assertEquals("Invalid user id 'abc'", ask("/users/abc", status = 400)["message"].asString())
        }

        @Test
        fun `the bank says what it is asked to say, in DummyJSON's words`() {
            val payment = """{"amount":104.97,"currency":"USD"}"""

            fun bank(status: Int) = send("/http/$status", payment, status)
            assertEquals(mapper.readTree("""{"status":200,"message":"OK"}"""), bank(200))
            assertEquals(
                mapper.readTree(
                    """{"status":402,"title":"Payment Required","type":"about:blank","detail":"Payment Required",
                    "message":"Payment Required"}"""
                ),
                bank(402)
            )
            assertEquals(503, bank(503)["status"].asInt())
            assertEquals("Status code '999' is not supported", send("/http/999", payment, 500)["message"].asString())
            assertEquals("Status code 'abc' is invalid", send("/http/abc", payment, 500)["message"].asString())
        }

        @Test
        fun `any question may be answered with a status that is asked for`() {
            assertEquals(send("/http/500", "{}", 500), ask("/http/500", status = 500))
        }

        @Test
        fun `an answer is held back for as long as it is asked to be, and no longer than DummyJSON does`() {
            val began = System.nanoTime()
            assertEquals(47, ask("/products/47?select=id&delay=120")["id"].asInt())
            assertTrue(System.nanoTime() - began >= 120_000_000)
            listOf("0", "", "1.5").forEach { assertEquals(47, ask("/products/47?delay=$it")["id"].asInt()) }

            fun refused(delay: String) = ask("/products/47?delay=$delay", status = 400)["message"].asString()
            assertEquals("Delay should be less than 5 seconds (5000 milliseconds)", refused("5001"))
            listOf("abc", "-5").forEach {
                assertEquals("Delay should be a positive number in milliseconds", refused(it))
            }
        }

        @Test
        fun `the shop's 35 products are on its two shelves, and no other shelf has any`() {
            assertEquals(30, ask("/products/category/kitchen-accessories")["products"].size())
            assertEquals(5, ask("/products/category/home-decoration?limit=0")["total"].asInt())
            assertEquals(emptyList<Int>(), ids(ask("/products/category/smartphones")))
        }

        @Test
        fun `a product is named in the language that is asked for, and in English where the shop does not speak it`() {
            fun name(language: String?) = ask("/products/47?select=title", language)["title"].asString()
            assertEquals("Table lamp", name(null))
            assertEquals("Abajur", name("tr-TR,tr;q=0.9,en;q=0.8"))
            assertEquals("أباجورة", name("ar"))
            assertEquals("Table lamp", name("de"))
            assertEquals("Abajur", name("de,tr;q=0.5"))
            assertEquals("Table lamp", name("not a language;;"))
        }

        @Test
        fun `a list is ordered and parted as it is asked`() {
            fun home(rest: String) = ids(ask("/products/category/home-decoration?$rest", "tr"))
            assertEquals(listOf(46, 44, 45, 47, 43), home("sortBy=price"))
            assertEquals(listOf(47, 45), home("sortBy=price&order=desc&skip=1&limit=2"))
            assertEquals(listOf(43, 44, 45, 46, 47), home("sortBy=nothing&order=desc"))
            assertEquals(emptyList<Int>(), home("skip=99"))
            val last = ask("/products/category/home-decoration?skip=4&limit=2")
            assertEquals(listOf(5, 4, 1), listOf("total", "skip", "limit").map { last[it].asInt() })
        }

        @Test
        fun `a search is answered as DummyJSON answers it, with the shop's own products alone`() {
            val ours = ask("/products/search?q=LAMP&limit=0&select=category,price,rating,stock,images")
            assertEquals(
                dummyJson("search-lamp")["products"].values().filter { it["id"].asInt() == 47 },
                ours["products"].values().toList()
            )
            assertEquals(listOf(1, 0, 1), listOf("total", "skip", "limit").map { ours[it].asInt() })
            assertEquals(35, ask("/products/search?q=")["total"].asInt())
            assertEquals(35, ask("/products/search")["total"].asInt())
            assertEquals(emptyList<Int>(), ids(ask("/products/search?q=bicycle")))
            assertEquals(listOf(68), ids(ask("/products/search?q=pan&sortBy=price&limit=1")))
        }

        @Test
        fun `a product is looked for by what it is called in the language that is asked for`() {
            fun found(words: String, language: String) = ids(ask("/products/search?limit=0&q={words}", language, words))
            assertEquals(listOf(52, 68), found("tava", "tr"))
            assertEquals(listOf(52, 68), found(" TAVA ", "tr"))
            assertEquals(emptyList<Int>(), found("tava", "en"))
            // Turkish has two of the letter, and each has a capital of its own.
            assertEquals(found("narenciye sıkacağı", "tr"), found("NARENCİYE SIKACAĞI", "tr"))
            assertEquals(listOf(47), found("أباجورة", "ar"))
        }

        @Test
        fun `what cannot be had is said in DummyJSON's words`() {
            assertEquals(dummyJson("not-found"), ask("/products/9999", status = 404))
            assertEquals("Product with id 'abc' not found", ask("/products/abc", status = 404)["message"].asString())
            assertEquals("Cart with id '999' not found", tellCart(999, "{}", status = 404)["message"].asString())
            val shelf = "/products/category/home-decoration"
            assertEquals(
                "Invalid 'limit' - should be a positive number",
                ask("$shelf?limit=x", status = 400)["message"].asString()
            )
            assertEquals(
                "Invalid 'order' - should be either 'asc' or 'desc'",
                ask("$shelf?sortBy=price&order=up", status = 400)["message"].asString()
            )
            tellCart(1, """{"merge":fal""", status = 400)
            ask("/nothing/here", status = 404)
        }

        @Test
        fun `the web app is let in, and another site is not`() {
            fun origin(asking: String) =
                mvc.get("/products/47") { header(HttpHeaders.ORIGIN, asking) }.andReturn().response
            assertEquals(
                "http://localhost:8191",
                origin("http://localhost:8191").getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN)
            )
            assertEquals(403, origin("https://example.test").status)
            mvc.options("/carts/1") {
                header(HttpHeaders.ORIGIN, "http://localhost:8192")
                header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.PUT.name())
                header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type")
            }.andExpect { status { isOk() } }
        }

        @Test
        fun `it says that it is there`() {
            assertEquals("ok", ask("/test")["status"].asString())
        }

        private fun JsonNode.without(vararg fields: String): JsonNode =
            apply { (this as ObjectNode).remove(fields.toList()) }
    }
