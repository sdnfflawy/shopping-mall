<template>
  <div class="wrap" style="max-width:640px">
    <div class="card">
      <h2 class="title center">회원 가입</h2>
      <Steps :current="1" />
      <div class="gap" style="justify-content:space-between">
        <label><input v-model="agree" type="checkbox" /> 이용약관 동의 (필수)</label>
        <a href="javascript:;" class="link" @click="open = !open">{{ open ? '∧' : '∨' }}</a>
      </div>
      <div v-if="open" class="scrollbox mt">{{ terms }}</div>
      <div class="gap mt" style="justify-content:center">
        <router-link to="/" class="btn">취소</router-link>
        <button class="btn primary" @click="next">다음</button>
      </div>
    </div>
  </div>
</template>

<script>
import Steps from '../../components/Steps.vue';
import { join } from '../../store/join';
import { TERMS } from '../../utils/terms';

export default {
  name: 'JoinAgree',
  components: { Steps },
  data() { return { agree: false, open: false, terms: TERMS }; },
  methods: {
    next() {
      if (!this.agree) { alert('이용약관에 동의해야 가입할 수 있습니다.'); return; }
      join.agreed = true;
      this.$router.push('/join/info');
    }
  }
};
</script>