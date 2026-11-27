<template>
  <div class="wrap">
    <!-- 메인 배너: 관리자(배너 관리)가 올린 이미지를 정해진 시간마다 자동으로 넘겨서 보여줍니다. -->
    <div class="banner" @mouseenter="stop" @mouseleave="start">
      <template v-if="banners.length">
        <div v-for="(b, i) in banners" :key="b.bannerId" class="slide" :class="{ on: i === cur, link: !!b.linkUrl }" @click="go(b)">
          <img :src="b.imagePath" alt="" />
          <div v-if="b.title" class="cap">{{ b.title }}</div>
        </div>
        <template v-if="banners.length > 1">
          <a class="nav prev" @click.prevent="move(-1)">‹</a>
          <a class="nav next" @click.prevent="move(1)">›</a>
          <div class="dots"><i v-for="(b, i) in banners" :key="b.bannerId" :class="{ on: i === cur }" @click="cur = i"></i></div>
        </template>
      </template>
      <!-- 등록된 배너가 없을 때 보여주는 기본 화면 -->
      <div v-else class="hero"><span>천지흑염소참진액</span></div>
    </div>

    <!-- 대표 상품 한 개 (가장 최근 등록한 판매중 상품) -->
    <router-link v-if="featured" :to="'/products/' + featured.productId" class="featured card">
      <div class="fimg"><Thumb :src="featured.imagePath" :text="featured.name" /></div>
      <div class="finfo">
        <span class="badge blue">대표 상품</span>
        <h2>{{ featured.name }}</h2>
        <div class="price">{{ won(featured.price) }}</div>
        <span class="btn primary">구매하러 가기 &gt;</span>
      </div>
    </router-link>

    <h3 v-if="recent.length" style="margin:26px 0 12px">상품 목록</h3>
    <div class="products"><ProductCard v-for="p in recent" :key="p.productId" :product="p" /></div>
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import ProductCard from '../../components/ProductCard.vue';
import { get } from '../../api';
import { won } from '../../utils/format';

export default {
  name: 'Main',
  components: { Thumb, ProductCard },
  data() { return { banners: [], seconds: 4, featured: null, recent: [], cur: 0, timer: null }; },
  created() {
    get('/main').then(d => {
      this.banners = d.banners || [];
      this.seconds = d.bannerSeconds || 4;
      this.featured = d.featured;
      this.recent = d.recent;
      this.start();
    }).catch(e => alert(e.message));
  },
  beforeDestroy() { this.stop(); },
  methods: {
    won,
    move(d) { this.cur = (this.cur + d + this.banners.length) % this.banners.length; },
    start() { this.stop(); if (this.banners.length > 1) this.timer = setInterval(() => this.move(1), this.seconds * 1000); },
    stop() { if (this.timer) { clearInterval(this.timer); this.timer = null; } },
    // 배너를 누르면: 사이트 안 주소(/products/1)는 화면 이동, https:// 주소는 새 창
    go(b) {
      if (!b.linkUrl) return;
      if (/^https?:\/\//.test(b.linkUrl)) window.open(b.linkUrl, '_blank', 'noopener');
      else this.$router.push(b.linkUrl);
    }
  }
};
</script>

<style scoped>
.banner {
  position: relative;
  height: 360px;
  border-radius: 12px;
  overflow: hidden;
  background: #dfe6f5;
  margin-bottom: 22px;
}
.slide {
  position: absolute;
  inset: 0;
  opacity: 0;
  transition: opacity .6s;
  pointer-events: none;
}
.slide.on {
  opacity: 1;
  z-index: 1;
  pointer-events: auto;
}
.slide.link {
  cursor: pointer;
}
.slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.hero {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2a44, #2f6fed);
  color: #fff;
  font-size: 38px;
  font-weight: 800;
  letter-spacing: -1px;
}
.cap {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 18px 24px;
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(transparent, rgba(0, 0, 0, .55));
}
.nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  width: 42px;
  height: 42px;
  line-height: 38px;
  text-align: center;
  font-size: 30px;
  color: #fff;
  background: rgba(0, 0, 0, .35);
  border-radius: 50%;
  cursor: pointer;
  user-select: none;
}
.prev {
  left: 14px;
}
.next {
  right: 14px;
}
.dots {
  position:
  absolute; bottom:
  12px; right: 18px;
  z-index: 2;
  display: flex;
  gap: 6px;
}
.dots i {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: rgba(255, 255, 255, .5);
  cursor: pointer;
}
.dots i.on {
  background: #fff;
}
.featured {
  display: flex;
  gap: 30px;
  align-items: center;
}
.fimg { 
  width: 260px;
  flex: none;
}
.finfo h2 {
  margin: 12px 0 8px;
  font-size: 26px;
}
.price {
  font-size: 22px;
  font-weight: 800;
  color: var(--blue);
  margin-bottom: 18px;
}
</style>