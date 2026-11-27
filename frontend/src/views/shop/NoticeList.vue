<template>
  <div class="wrap">
    <h2 class="title">공지사항</h2>
    <table class="tbl">
      <thead><tr><th style="width:80px">No</th><th class="left">제목</th><th style="width:130px">작성시간</th></tr></thead>
      <tbody>
        <tr v-for="n in page.list" :key="n.noticeId" class="click" @click="$router.push('/notice/' + n.noticeId)">
          <td><span v-if="n.featuredYn === 'Y'" class="badge blue">대표</span><span v-else>{{ n.seqNo }}</span></td>
          <td class="left">{{ n.title }}</td><td>{{ day(n.regDt) }}</td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="3" class="empty">등록된 공지사항이 없습니다.</td></tr>
      </tbody>
    </table>
    <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
  </div>
</template>

<script>
import Paging from '../../components/Paging.vue';
import { get } from '../../api';
import { day } from '../../utils/format';

export default {
  name: 'NoticeList',
  components: { Paging },
  data() { return { page: { list: [], page: 1, size: 10, total: 0 } }; },
  created() { this.load(1); },
  methods: { day, load(p) { get('/notices', { page: p, size: 10 }).then(d => { this.page = d; }).catch(e => alert(e.message)); } }
};
</script>