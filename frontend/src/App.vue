<template>
  <div id="app">
    <router-view />
    <div v-if="loading.show" class="loading-overlay">
      <div class="loading-box">
        <div class="loading-spinner"></div>
        <div style="font-weight:600;color:#33405c">처리하고 있습니다...</div>
      </div>
    </div>
  </div>
</template>

<script>
import { loading } from './store/loading';

export default { name: 'App', data() { return { loading }; } };
</script>