<template>
  <Modal title="리뷰작성" width="480px" @close="$emit('close')">
    <h3 style="margin-top:0">{{ item.productName }}</h3>
    <label class="muted">어떤 점이 좋았나요? (10자 이상)</label>
    <textarea v-model="content" rows="6" maxlength="2000" placeholder="상품에 대한 후기를 남겨주세요."></textarea>
    <div class="gap mt">
      <input ref="file" type="file" accept="image/*" style="display:none" @change="pick" />
      <button class="btn sm" @click="$refs.file.click()">이미지 첨부</button>
      <span class="muted" v-if="!imagePath">(선택사항)</span>
      <button v-else class="btn sm danger" @click="imagePath = ''">이미지 삭제</button>
    </div>
    <Thumb v-if="imagePath" :src="imagePath" style="max-width:160px;margin-top:10px" />
    <template slot="footer">
      <button class="btn" @click="$emit('close')">취소</button>
      <button class="btn primary" :disabled="busy" @click="submit">등록</button>
    </template>
  </Modal>
</template>

<script>
import Modal from './Modal.vue';
import Thumb from './Thumb.vue';
import { post, upload } from '../api';

export default {
  name: 'ReviewWriteModal',
  components: { Modal, Thumb },
  props: { item: Object },
  data() { return { content: '', imagePath: '', busy: false }; },
  methods: {
    pick(e) {
      const f = e.target.files[0];
      e.target.value = '';
      if (!f) return;
      upload(f).then(url => { this.imagePath = url; }).catch(err => alert(err.message));
    },
    submit() {
      if (this.content.trim().length < 10) { alert('리뷰 내용은 10자 이상 입력해야 합니다.'); return; }
      this.busy = true;
      post('/reviews', { orderItemId: this.item.itemId, content: this.content, imagePath: this.imagePath })
        .then(r => { alert('리뷰가 등록되었습니다.'); this.$emit('saved', r); })
        .catch(err => { alert(err.message); })
        .then(() => { this.busy = false; });
    }
  }
};
</script>