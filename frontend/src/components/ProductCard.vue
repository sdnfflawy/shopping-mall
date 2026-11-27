<template>
  <router-link :to="'/products/' + product.productId" class="pcard">
    <span v-if="product.status === 'SOLDOUT'" class="soldout">품절</span>
    <Thumb :src="product.imagePath" :text="product.name" />
    <div class="info">
      <div class="nm">{{ product.name }}</div>
      <span class="pr">{{ won(product.price) }}</span>
      <span v-if="product.consumerPrice > product.price" class="cons">{{ won(product.consumerPrice) }}</span>
    </div>
  </router-link>
</template>

<script>
import Thumb from './Thumb.vue';
import { won } from '../utils/format';

export default { name: 'ProductCard', components: { Thumb }, props: { product: Object }, methods: { won } };
</script>