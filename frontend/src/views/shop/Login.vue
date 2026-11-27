<template>
  <div class="wrap" style="max-width:460px">
    <div class="card">
      <h2 class="title center">로그인</h2>
      <div class="form-row"><label class="lb">아이디</label>
        <div class="ctl"><input v-model.trim="id" type="text" autocomplete="username" maxlength="50" @keyup.enter="submit" /></div></div>
      <div class="form-row"><label class="lb">비밀번호</label>
        <div class="ctl"><input v-model="pw" type="password" autocomplete="current-password" maxlength="100" @keyup.enter="submit" /></div></div>
      <p v-if="msg" class="err center">{{ msg }}</p>
      <button class="btn primary block" :disabled="busy" @click="submit">로그인</button>
      <p class="center muted" style="margin:14px 0 0">
        <router-link to="/find-id">아이디 찾기</router-link> &nbsp;|&nbsp; <a href="javascript:;" @click="soon">비밀번호 찾기</a>
      </p>
      <router-link to="/join" class="btn block mt center" style="display:block">회원가입</router-link>
    </div>
    <p class="center muted" style="font-size:12px">일반 사용자 계정으로 로그인합니다. 사업자 회원은 광고캐시백 전산에서 따로 등록합니다.</p>
  </div>
</template>

<script>
import { auth } from '../../store/auth';
import { post } from '../../api';

export default {
  name: 'Login',
  data() { return { id: '', pw: '', msg: '', busy: false }; },
  methods: {
    soon() { alert('준비 중인 기능입니다. 고객센터로 문의해 주세요.'); },
    submit() {
      if (!this.id || !this.pw) { this.msg = '아이디와 비밀번호를 입력하세요.'; return; }
      this.busy = true; this.msg = '';
      post('/auth/login', { memberId: this.id, password: this.pw })
        .then(u => {
          auth.user = u;
          const r = this.$route.query.redirect;
          this.$router.push(r || (u.role === 'ADMIN' ? '/admin' : '/'));
        })
        .catch(e => { this.msg = e.message; })
        .then(() => { this.busy = false; });
    }
  }
};
</script>