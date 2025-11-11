import { config } from '@vue/test-utils'

config.global.mocks = {
  __APP_ENV__: 'test',
}
