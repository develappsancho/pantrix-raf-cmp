/*
 * Mocha's two seconds, raised: a test that draws waits for Skia the first time. Twenty still catch one that hangs.
 * Kotlin appends every file of this folder to the karma.conf.js it writes, where `config` is in scope.
 */
(function (config) {
  const client = config.client || {};
  config.set({ client: Object.assign({}, client, { mocha: Object.assign({}, client.mocha, { timeout: 20000 }) }) });
})(config);
