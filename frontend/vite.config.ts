/// <reference types="vitest" />
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'node:path'
import Components from 'unplugin-vue-components/vite'
import AutoImport from 'unplugin-auto-import/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import ElementPlus from 'unplugin-element-plus/vite'
import { visualizer } from 'rollup-plugin-visualizer'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver({ importStyle: 'sass' })],
      dts: './auto-imports.d.ts',
      eslintrc: {
        enabled: false,
      },
    }),
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'sass' })],
      dts: './components.d.ts',
    }),
    ElementPlus({
      useSource: true,
      defaultLocale: 'zh-cn',
    }),
    process.env.ANALYZE === 'true'
      ? visualizer({
          filename: 'dist/stats.html',
          template: 'treemap',
          gzipSize: true,
          brotliSize: true,
        })
      : undefined,
  ].filter(Boolean),
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  build: {
    chunkSizeWarningLimit: 700,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id.includes('node_modules')) {
            if (id.includes('element-plus')) {
              const componentMatch = id.match(/element-plus\/es\/components\/([^/]+)/)
              if (componentMatch) {
                const name = componentMatch[1].replace(/\W+/g, '-')
                const specialMap: Record<string, string> = {
                  table: 'element-plus-table',
                  form: 'element-plus-form',
                  'date-picker': 'element-plus-date',
                  dialog: 'element-plus-overlay',
                  drawer: 'element-plus-overlay',
                }
                if (specialMap[componentMatch[1]]) {
                  return specialMap[componentMatch[1]]
                }
                return `element-plus-${name}`
              }
              if (id.includes('/es/directives/')) return 'element-plus-directives'
              return 'element-plus-runtime'
            }
            if (id.includes('vue-router') || id.includes('pinia') || id.includes('vue')) {
              return 'vue'
            }
            if (id.includes('axios')) {
              return 'vendor'
            }
          }
        },
      },
    },
  },
  // @ts-ignore vitest config
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: './vitest.setup.ts',
  },
})
