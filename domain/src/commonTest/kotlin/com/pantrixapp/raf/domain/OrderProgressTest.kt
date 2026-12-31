package com.pantrixapp.raf.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class OrderProgressTest {
    private val order = sampleOrders.first()

    @Test
    fun `an order goes its way by the clock`() {
        val steps = mapOf(
            // The device's clock was set back.
            sampleTime(26, 8, 41) to OrderStep.Received,
            sampleTime(26, 8, 42) to OrderStep.Received,
            sampleTime(26, 9, 10) to OrderStep.OffTheShelf,
            sampleTime(30, 7, 59) to OrderStep.OffTheShelf,
            sampleTime(30, 8) to OrderStep.OnTheRound,
            sampleTime(30, 13, 59) to OrderStep.OnTheRound,
            sampleTime(30, 14) to OrderStep.Delivered,
            sampleTime(31) to OrderStep.Delivered
        )
        steps.forEach { (now, step) ->
            assertEquals(step, order.stepAt(now), "$now")
            assertEquals(step == OrderStep.Delivered, order.isDeliveredAt(now), "$now")
        }
    }

    @Test
    fun `the samples come to what they are drawn with`() {
        assertEquals(listOf(7496, 5998, 4595), sampleOrders.map { it.bill.total.cents })
        assertEquals(sampleOrders.flatMap { order -> order.lines.map { it.id } }.toSet(), sampleOrdered.keys)
    }
}
