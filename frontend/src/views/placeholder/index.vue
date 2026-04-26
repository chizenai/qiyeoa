<template>
  <div class="placeholder-container">
    <el-empty description="功能开发中...">
      <template #image>
        <el-icon :size="60" style="color: #c0c4cc;"><DocumentRemove /></el-icon>
      </template>
    </el-empty>
  </div>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.placeholder-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}
</style>
