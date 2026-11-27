<template>
  <div class="wrap">
    <div class="gap" style="margin-bottom:16px">
      <h2 class="title" style="margin:0">쇼핑몰</h2><span class="spacer"></span>
      <select v-model="sort" @change="load(1)">
        <option value="">-정렬방식- (최신순)</option>
        <option value="name">상품명 (가나다순)</option>
        <option value="priceAsc">낮은 가격</option>
        <option value="priceDesc">높은 가격</option>
      </select>
    </div>
    <div class="products"><ProductCard v-for="p in page.list" :key="p.productId" :product="p" /></div>
    <p v-if="!page.list.length" class="card center muted">등록된 상품이 없습니다.</p>
    <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
  </div>
</template>

<script>
import ProductCard from '../../components/ProductCard.vue';
import Paging from '../../components/Paging.vue';
import { get } from '../../api';

export default {
  name: 'GoodsList',
  components: { ProductCard, Paging },
  data() { return { sort: '', page: { list: [], page: 1, size: 12, total: 0 } }; },
  created() { this.load(1); },
  methods: { load(p) { get('/products', { sort: this.sort, page: p, size: 12 }).then(d => { this.page = d; }).catch(e => alert(e.message)); } }
};
</script>