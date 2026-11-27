<template>
  <div class="thumb" :class="{ sm: small }">
    <img v-if="src" :src="src" alt="" />
    <span v-else>{{ text || 'NO IMAGE' }}</span>
  </div>
</template>

<script>
export default { name: 'Thumb', props: { src: String, text: String, small: Boolean } };
</script>