<script setup lang="ts">
import { RouterView, useRoute } from 'vue-router'
import { computed } from 'vue'
import AppHeader from '@/components/common/AppHeader.vue'
import AppSidebar from '@/components/common/AppSidebar.vue'

const route = useRoute()
const showLayout = computed(() => route.meta.requiresLayout !== false)
</script>

<template>
  <div v-if="showLayout" class="app-shell">
    <AppSidebar />
    <div class="flex-1 flex flex-col">
      <AppHeader />
      <main>
        <RouterView />
      </main>
    </div>
  </div>
  <RouterView v-else />
</template>
