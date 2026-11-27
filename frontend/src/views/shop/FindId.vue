<template>
  <div class="wrap" style="max-width:460px">
    <div class="card">
      <h2 class="title center">아이디 찾기</h2>

      <template v-if="!result">
        <p class="muted center" style="font-size:13px;margin:0 0 14px">회원가입 때 입력한 이름과 휴대전화 번호를 입력하세요.</p>
        <div class="form-row"><label class="lb">이름</label>
          <div class="ctl"><input v-model.trim="name" type="text" maxlength="50" @keyup.enter="submit" /></div></div>
        <div class="form-row"><label class="lb">휴대전화</label>
          <div class="ctl"><input :value="phone" type="text" maxlength="13" placeholder="010-0000-0000"
                                  @input="phone = fmtPhone($event.target.value)" @keyup.enter="submit" /></div></div>
        <p v-if="msg" class="err center">{{ msg }}</p>
        <button class="btn primary block" :disabled="busy" @click="submit">아이디 찾기</button>
      </template>

      <template v-else>
        <p class="center" style="margin:0 0 10px">입력하신 정보로 가입된 아이디입니다.</p>
        <div v-for="(r, i) in result" :key="i" class="center" style="padding:14px;border:1px solid #ddd;border-radius:6px;margin-bottom:8px">
          <b style="font-size:18px;letter-spacing:1px">{{ r.memberId }}</b>
          <div v-if="r.regDt" class="muted" style="font-size:12px;margin-top:4px">가입일 {{ r.regDt }}</div>
        </div>
        <p class="muted center" style="font-size:12px;margin:8px 0 0"></p>
        <router-link to="/login" class="btn primary block mt center" style="display:block">로그인하러 가기</router-link>
        <button class="btn block mt" @click="reset">다시 찾기</button>
      </template>

      <p class="center muted" style="margin:14px 0 0">
        <router-link to="/login">로그인</router-link> &nbsp;|&nbsp; <router-link to="/join">회원가입</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { post } from '../../api';
import { fmtPhone, validPhone } from '../../utils/format';

export default {
  name: 'FindId',
  data() { return { name: '', phone: '', msg: '', busy: false, result: null }; },
  methods: {
    fmtPhone,
    submit() {
      if (!this.name || !this.phone) { this.msg = '이름과 휴대전화 번호를 입력하세요.'; return; }
      if (!validPhone(this.phone)) { this.msg = '휴대전화 번호를 올바르게 입력하세요.'; return; }
      this.busy = true; this.msg = '';
      post('/auth/find-id', { name: this.name, phone: this.phone })
        .then(list => { this.result = list; })
        .catch(e => { this.msg = e.message; })
        .then(() => { this.busy = false; });
    },
    reset() { this.result = null; this.name = ''; this.phone = ''; this.msg = ''; }
  }
};
</script>
