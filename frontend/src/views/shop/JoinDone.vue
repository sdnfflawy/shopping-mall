<template>
  <div class="wrap" style="max-width:560px">
    <div class="card center" v-if="r">
      <h2 class="title">회원 가입 완료</h2>
      <Steps :current="3" />
      <p style="font-size:16px">회원가입이 완료 되었습니다.</p>
      <div class="kv" style="text-align:left;margin:18px 0">
        <div class="k">아이디</div><div>{{ r.memberId }}</div>
        <div class="k">이름</div><div>{{ r.name }}</div>
        <div class="k">전화번호</div><div>{{ r.phone }}</div>
      </div>
      <router-link to="/" class="btn primary">메인으로 이동</router-link>
    </div>
  </div>
</template>

<script>
import Steps from '../../components/Steps.vue';
import { join } from '../../store/join';

export default {
  name: 'JoinDone',
  components: { Steps },
  data() { return { r: join.result }; },
  created() { if (!this.r) this.$router.replace('/'); }
};
</script>