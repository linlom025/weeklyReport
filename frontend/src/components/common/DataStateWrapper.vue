<template>
  <div class="wrapper">
    <div v-if="loading" class="state">
      <el-skeleton :rows="skeletonRows" animated />
    </div>
    <div v-else-if="errorMessage" class="state">
      <el-result icon="warning" title="加载失败" :sub-title="errorMessage">
        <template #extra>
          <el-button type="primary" @click="$emit('retry')">重试</el-button>
        </template>
      </el-result>
    </div>
    <div v-else>
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  loading?: boolean
  errorMessage?: string
  skeletonRows?: number
}>()

defineEmits<{
  (e: 'retry'): void
}>()
</script>

<style scoped>
.state {
  padding: 24px;
}
</style>
