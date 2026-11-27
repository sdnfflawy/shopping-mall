<template>
  <Modal title="리뷰보기" width="480px" @close="$emit('close')">
    <div v-if="r">
      <div class="kv">
        <div class="k">작성자</div><div>{{ r.memberId }}</div>
        <div class="k">작성일시</div><div>{{ r.regDt }}</div>
        <div class="k">제품</div><div>{{ r.productName }}</div>
      </div>
      <p class="pre">{{ r.content }}</p>
      <Thumb v-if="r.imagePath" :src="r.imagePath" />
    </div>
    <p v-else class="muted center">불러오는 중...</p>
    <template slot="footer"><button class="btn" @click="$emit('close')">닫기</button></template>
  </Modal>
</template>

<script>
import Modal from './Modal.vue';
import Thumb from './Thumb.vue';
import { get } from '../api';

export default {
  name: 'ReviewViewModal',
  components: { Modal, Thumb },
  props: { reviewId: Number },
  data() { return { r: null }; },
  created() {
    get('/reviews/' + this.reviewId).then(d => { this.r = d; }).catch(e => { alert(e.message); this.$emit('close'); });
  }
};
</script>