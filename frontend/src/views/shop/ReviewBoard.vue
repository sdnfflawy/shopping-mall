<template>
  <div class="wrap">
    <h2 class="title">상품 리뷰</h2>
    <table class="tbl">
      <thead><tr><th style="width:160px">상품</th><th class="left">후기</th><th style="width:120px">작성자</th><th style="width:120px">작성일</th></tr></thead>
      <tbody>
        <tr v-for="r in page.list" :key="r.reviewId" class="click" @click="viewId = r.reviewId">
          <td>{{ r.productName }}</td><td class="left">{{ r.content.length > 50 ? r.content.slice(0, 50) + '…' : r.content }} <span v-if="r.imagePath">📷</span></td>
          <td>{{ r.memberId }}</td><td>{{ day(r.regDt) }}</td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="4" class="empty">등록된 리뷰가 없습니다.</td></tr>
      </tbody>
    </table>
    <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
    <ReviewViewModal v-if="viewId" :reviewId="viewId" @close="viewId = null" />
  </div>
</template>

<script>
import Paging from '../../components/Paging.vue';
import ReviewViewModal from '../../components/ReviewViewModal.vue';
import { get } from '../../api';
import { day } from '../../utils/format';

export default {
  name: 'ReviewBoard',
  components: { Paging, ReviewViewModal },
  data() { return { page: { list: [], page: 1, size: 10, total: 0 }, viewId: null }; },
  created() { this.load(1); },
  methods: { day, load(p) { get('/reviews', { page: p, size: 10 }).then(d => { this.page = d; }).catch(e => alert(e.message)); } }
};
</script>