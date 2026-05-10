const { createProxyMiddleware } = require('http-proxy-middleware');

module.exports = function (app) {
  // Proxy /auth/* and /api/* to API Gateway on port 9999
  // Using pathFilter inside options for compatibility with http-proxy-middleware v3
  app.use(
    createProxyMiddleware({
      pathFilter: ['/auth', '/api'],
      target: 'http://localhost:9999',
      changeOrigin: true,
    })
  );
};

