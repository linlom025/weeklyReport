import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import DataStateWrapper from './DataStateWrapper.vue'

describe('DataStateWrapper', () => {
  it('renders slot when not loading or error', () => {
    const wrapper = mount(DataStateWrapper, {
      slots: {
        default: '<p>content</p>',
      },
    })
    expect(wrapper.text()).toContain('content')
  })

  it('shows loading state', () => {
    const wrapper = mount(DataStateWrapper, {
      props: { loading: true },
    })
    expect(wrapper.text()).toContain('加载中')
  })

  it('shows error and emit retry', async () => {
    const wrapper = mount(DataStateWrapper, {
      props: { errorMessage: '出错了' },
    })
    await wrapper.find('button').trigger('click')
    expect(wrapper.emitted()).toHaveProperty('retry')
  })
})
