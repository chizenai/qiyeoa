<template>
  <router-view />
</template>

<script setup>
import { useKeyboardShortcuts } from '@/composables/useKeyboardShortcuts'

useKeyboardShortcuts()
</script>

<style>
#app {
  width: 100%;
  height: 100%;
}
</style>
