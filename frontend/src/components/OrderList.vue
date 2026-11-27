<template>
  <div>
    <div v-if="!orders.length" class="card center muted">주문 내역이 없습니다.</div>
    <div v-for="o in orders" :key="o.orderNo" class="card" style="padding:0;overflow:hidden">
      <div class="gap" style="padding:12px 18px;background:#f3f6fc">
        <b>{{ day(o.orderDt) }}</b><span class="muted">({{ o.orderNo }})</span>
        <span class="spacer"></span>
        <router-link :to="'/orders/' + o.orderNo" class="link">상세보기 &gt;</router-link>
      </div>
      <div v-for="it in o.items" :key="it.itemId" class="gap" style="padding:14px 18px;border-top:1px solid #eee">
        <Thumb :src="it.imagePath" :text="it.productName" small />
        <div style="flex:1;min-width:140px">
          <div><b>{{ it.productName }}</b></div>
          <div class="muted">{{ won(it.price) }} ({{ it.qty }}개)</div>
        </div>
        <div style="min-width:170px">{{ itemStatusText(o, it) }}</div>
        <div style="width:90px;text-align:right">
          <template v-if="canReview(o, it)">
            <button v-if="!it.reviewId" class="btn sm primary" @click="writeFor = it">리뷰 작성</button>
            <button v-else class="btn sm" @click="viewId = it.reviewId">리뷰 보기</button>
          </template>
        </div>
      </div>
    </div>
    <ReviewWriteModal v-if="writeFor" :item="writeFor" @close="writeFor = null" @saved="saved" />
    <ReviewViewModal v-if="viewId" :reviewId="viewId" @close="viewId = null" />
  </div>
</template>

<script>
import Thumb from './Thumb.vue';
import ReviewWriteModal from './ReviewWriteModal.vue';
import ReviewViewModal from './ReviewViewModal.vue';
import { day, won, itemStatusText, canReview } from '../utils/format';

// 마이페이지/주문조회 공통: 주문 목록 + 리뷰 작성/보기 버튼(배송완료 주문만)
export default {
  name: 'OrderList',
  components: { Thumb, ReviewWriteModal, ReviewViewModal },
  props: { orders: { type: Array, default: () => [] } },
  data() { return { writeFor: null, viewId: null }; },
  methods: {
    day, won, itemStatusText, canReview,
    saved() { this.writeFor = null; this.$emit('reload'); }
  }
};
</script>