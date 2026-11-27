// 개발서버(npm run serve): 화면은 8082, /api 와 /uploads 요청은 백엔드(7100)로 전달합니다.
// 브라우저는 8082 하나만 보므로 CORS 설정이 필요 없고, 로그인 세션 쿠키도 그대로 동작합니다.
module.exports = {
  lintOnSave: false,
  devServer: {
    host: '0.0.0.0',
    port: 8082,
    disableHostCheck: true,
    proxy: {
      '/api': { target: 'http://localhost:7100', changeOrigin: true },
      '/uploads': { target: 'http://localhost:7100', changeOrigin: true }
    }
  }
};