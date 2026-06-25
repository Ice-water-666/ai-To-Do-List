import { defineConfig, type Plugin } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import path from 'node:path'

/**
 * 为所有 text/* 响应强制加上 charset=UTF-8，
 * 并禁用浏览器缓存，避免 Edge 缓存旧版乱码资源。
 * 解决 Edge/Chrome 在 Windows 中文环境下将 text/javascript/text/html
 * 默认识别为 GBK 导致的源码中文乱码。
 */
function utf8CharsetPlugin(): Plugin {
  const patchResponse = (res: any) => {
    // Intercept setHeader
    const originalSetHeader = res.setHeader.bind(res)
    res.setHeader = function (name: string, value: unknown) {
      if (
        typeof name === 'string' &&
        name.toLowerCase() === 'content-type' &&
        typeof value === 'string' &&
        /^text\//i.test(value) &&
        !/charset=/i.test(value)
      ) {
        value = value + '; charset=UTF-8'
      }
      return originalSetHeader(name, value as any)
    }
    // Intercept writeHead - some libraries call writeHead instead of setHeader
    const originalWriteHead = res.writeHead.bind(res)
    res.writeHead = function (statusCode: number, ...args: any[]) {
      let headers: any = args[0]
      if (typeof headers === 'string') {
        // (statusCode, statusMessage, headers)
        headers = args[1]
      }
      if (headers && typeof headers === 'object') {
        for (const k of Object.keys(headers)) {
          if (k.toLowerCase() === 'content-type' && /^text\//i.test(headers[k]) && !/charset=/i.test(headers[k])) {
            headers[k] = headers[k] + '; charset=UTF-8'
          }
        }
      }
      return originalWriteHead(statusCode, ...args)
    }
    // Inject no-store for all responses to prevent Edge from caching
    res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate, max-age=0')
    res.setHeader('Pragma', 'no-cache')
  }
  return {
    name: 'utf8-charset-headers',
    configureServer(server) {
      server.middlewares.use((_req, res, next) => {
        patchResponse(res)
        next()
      })
    },
    configurePreviewServer(server) {
      server.middlewares.use((_req, res, next) => {
        patchResponse(res)
        next()
      })
    }
  }
}

export default defineConfig({
  plugins: [
    utf8CharsetPlugin(),
    vue(),
    AutoImport({ resolvers: [ElementPlusResolver()] }),
    Components({ resolvers: [ElementPlusResolver()] })
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5173,
    host: '0.0.0.0',
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
