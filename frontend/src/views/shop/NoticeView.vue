<template>
  <div class="wrap" style="max-width:860px">
    <h2 class="title">공지사항</h2>
    <div class="card" v-if="n">
      <h3 style="margin-top:0">{{ n.title }}</h3>
      <div class="muted" style="margin-bottom:18px">{{ n.regDt.slice(0, 10).replace(/-/g, '.') }}</div>
      <div class="pre">{{ n.content }}</div>
    </div>
    <router-link to="/notice" class="btn">목록</router-link>
  </div>
</template>

<script>
import { get } from '../../api';

export default {
  name: 'NoticeView',
  data() { return { n: null }; },
  created() { get('/notices/' + this.$route.params.id).then(d => { this.n = d; }).catch(e => { alert(e.message); this.$router.push('/notice'); }); }
};
</script>