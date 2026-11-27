<template>
  <div class="modal-mask">
    <div class="modal" :style="{ width: width }">
      <div class="modal-head"><span>{{ title }}</span><button class="x" @click="$emit('close')">×</button></div>
      <div class="modal-body"><slot /></div>
      <div v-if="$slots.footer" class="modal-foot"><slot name="footer" /></div>
    </div>
  </div>
</template>

<script>
// 화면 안에 뜨는 팝업창. (기획안의 "팝업창"은 이 모달로 구현)
export default {
  name: 'Modal',
  props: { title: { type: String, default: '' }, width: { type: String, default: '560px' } }
};
</script>