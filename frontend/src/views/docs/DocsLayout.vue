<script setup lang="ts">
</script>

<template>
  <div class="docs-layout">
    <div class="docs-toolbar">
      <slot name="toolbar"></slot>
    </div>
    <router-view />
  </div>
</template>

<style scoped>
.docs-layout {
  padding: 20px;
}

.docs-toolbar {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-bottom: 10px;
}

@media print {
  .docs-layout {
    padding: 0;
  }
  .docs-toolbar {
    display: none;
  }
  @page {
    margin: 16mm 14mm;
  }
}
</style>


