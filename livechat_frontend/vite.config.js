import { fileURLToPath, URL } from 'url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  assetsInclude: ['**/*.woff', '**/*.woff2'],
  css: {
    preprocessorOptions: {
      sass: {
        additionalData: ``,
      },
    },
  },
  server: {
    watch: {
      usePolling: true,
      interval: 1000,
    },
  },
  devServer: {
    proxy: {
      '/api': {
        target: function (path, req) {
          // Determine the target based on the request
          if (req.headers.host === 'www.hualong.xyz') {
            return 'https://api.hualong.xyz';
          } else if (req.headers.host === 'newakfrontend.loanbackend.xyz') {
            return 'https://newapi.loanbackend.xyz';
          } else if (req.headers.host === 'hl8888.vip') {
            return 'https://api.hl8888.vip';
          } else if (req.headers.host === 'hl666666.xyz') {
            return 'https://api.hl666666.xyz';
          } else if (req.headers.host === 'hl008.me') {
              return 'https://api.hl008.me';
          } else if (req.headers.host === 'newakfrontend.loanbackend.xyz') {
            return 'https://newapi.loanbackend.xyz';
          } else {
            // Default target
            return 'https://api.hualong.xyz';
          }
        },
        changeOrigin: true,
        pathRewrite: {
          '^/api': ''
        }
      }
    },
    headers: {
      'Access-Control-Allow-Origin': '*',
      'Content-Type': 'application/vnd.android.package-archive',
    },
  },
});







