<template>
  <div class="wrap" style="max-width:640px">
    <div class="card">
      <h2 class="title center">회원 가입</h2>
      <Steps :current="2" />
      <div class="form-row"><label class="lb">아이디<i class="req">*</i></label>
        <div class="ctl">
          <div class="inline">
            <input v-model.trim="f.memberId" type="text" maxlength="20" placeholder="영문 소문자+숫자 5~20자" @input="idState = ''" />
            <button class="btn" @click="checkId">중복확인</button>
          </div>
          <span v-if="idState === 'ok'" class="ok">사용할 수 있는 아이디입니다.</span>
          <span v-if="idState === 'dup'" class="err">이미 사용 중인 아이디입니다.</span>
        </div></div>
      <div class="form-row"><label class="lb">비밀번호<i class="req">*</i></label>
        <div class="ctl"><input v-model="f.password" type="password" maxlength="20" placeholder="영문+숫자 포함 8~20자" autocomplete="new-password" /></div></div>
      <div class="form-row"><label class="lb">비밀번호 확인<i class="req">*</i></label>
        <div class="ctl"><input v-model="pw2" type="password" maxlength="20" autocomplete="new-password" />
          <span v-if="pw2 && f.password !== pw2" class="err">비밀번호가 일치하지 않습니다.</span></div></div>
      <div class="form-row"><label class="lb">이름<i class="req">*</i></label>
        <div class="ctl"><input v-model.trim="f.name" type="text" maxlength="50" /></div></div>
      <div class="form-row"><label class="lb">주소<i class="req">*</i></label>
        <AddressFields :zip.sync="f.zip" :addr.sync="f.addr" :addrDetail.sync="f.addrDetail" /></div>
      <div class="form-row"><label class="lb">휴대전화<i class="req">*</i></label>
        <div class="ctl">
          <div class="inline">
            <input :value="f.phone" type="text" maxlength="13" placeholder="010-0000-0000" @input="f.phone = fmtPhone($event.target.value); phoneState = ''" />
            <button class="btn" @click="checkPhone">중복확인</button>
          </div>
          <span v-if="phoneState === 'ok'" class="ok">사용할 수 있는 전화번호입니다.</span>
          <span v-if="phoneState === 'dup'" class="err">이미 가입된 전화번호입니다. <router-link to="/find-id">아이디 찾기</router-link></span>
        </div></div>
      <div class="form-row"><label class="lb">통신사<i class="req">*</i></label>
        <div class="radios"><label v-for="c in carriers" :key="c[0]"><input v-model="f.carrier" type="radio" :value="c[0]" /> {{ c[1] }}</label></div></div>
      <div class="form-row"><label class="lb">이메일</label>
        <div class="ctl"><input v-model.trim="f.email" type="email" maxlength="100" placeholder="example@naver.com (선택)" /></div></div>
      <p class="muted" style="font-size:13px;margin:14px 0 0"><i class="req">*</i> 표시는 필수 입력 항목입니다.</p>
      <div class="gap mt" style="justify-content:center">
        <router-link to="/" class="btn">취소</router-link>
        <button class="btn primary" :disabled="busy" @click="submit">가입하기</button>
      </div>
      <p class="center muted" style="font-size:13px;margin:14px 0 0">이미 가입하셨나요? <router-link to="/find-id">아이디 찾기</router-link></p>
    </div>
  </div>
</template>

<script>
import Steps from '../../components/Steps.vue';
import AddressFields from '../../components/AddressFields.vue';
import { join } from '../../store/join';
import { get, post } from '../../api';
import { CARRIERS, fmtPhone, validPhone, validEmail, validPassword } from '../../utils/format';

// 받침이 있으면 '을', 없으면 '를'  (예: 이름을 / 휴대전화를)
const josa = w => { const c = w.charCodeAt(w.length - 1); return c >= 0xac00 && c <= 0xd7a3 && (c - 0xac00) % 28 ? '을' : '를'; };

export default {
  name: 'JoinInfo',
  components: { Steps, AddressFields },
  data() {
    return {
      f: { memberId: '', password: '', name: '', carrier: '', phone: '', email: '', zip: '', addr: '', addrDetail: '' },
      pw2: '', idState: '', phoneState: '', busy: false, carriers: CARRIERS
    };
  },
  created() { if (!join.agreed) this.$router.replace('/join'); },
  methods: {
    fmtPhone,
    checkId() {
      if (!/^[a-z0-9]{5,20}$/.test(this.f.memberId)) { alert('아이디는 영문 소문자와 숫자 5~20자로 입력하세요.'); return; }
      get('/auth/check-id', { memberId: this.f.memberId }).then(ok => { this.idState = ok ? 'ok' : 'dup'; }).catch(e => alert(e.message));
    },
    checkPhone() {
      if (!validPhone(this.f.phone)) { alert('휴대전화 번호를 올바르게 입력하세요.'); return; }
      get('/auth/check-phone', { phone: this.f.phone }).then(ok => { this.phoneState = ok ? 'ok' : 'dup'; }).catch(e => alert(e.message));
    },
    submit() {
      const f = this.f;
      // 1) 필수 항목 중 비어 있는 것을 모아서 한 번에 알림:  "이름, 휴대전화를 입력해야 합니다."
      const missing = [];
      if (!f.memberId) missing.push('아이디');
      if (!f.password) missing.push('비밀번호');
      if (!this.pw2) missing.push('비밀번호 확인');
      if (!f.name) missing.push('이름');
      if (!f.zip || !f.addr) missing.push('주소');
      if (!(f.addrDetail || '').trim()) missing.push('상세주소');   // 상세주소가 없으면 배송 불가
      if (!f.phone) missing.push('휴대전화');
      if (!f.carrier) missing.push('통신사');
      if (missing.length) {
        const last = missing[missing.length - 1];
        return alert(missing.join(', ') + josa(last) + ' 입력해야 합니다.');
      }
      // 2) 입력은 했지만 형식이 틀린 경우
      if (!/^[a-z0-9]{5,20}$/.test(f.memberId)) return alert('아이디는 영문 소문자와 숫자 5~20자로 입력하세요.');
      if (this.idState !== 'ok') return alert('아이디 중복확인을 해주세요.');
      if (!validPassword(f.password)) return alert('비밀번호는 영문과 숫자를 포함해 8~20자로 입력하세요.');
      if (f.password !== this.pw2) return alert('비밀번호 확인이 일치하지 않습니다.');
      if (!validPhone(f.phone)) return alert('휴대전화 번호를 올바르게 입력하세요.');
      if (this.phoneState === 'dup') return alert('이미 가입된 전화번호입니다.');
      if (this.phoneState !== 'ok') return alert('휴대전화 중복확인을 해주세요.');
      if (f.email && !validEmail(f.email)) return alert('이메일 형식이 올바르지 않습니다. (이메일은 입력하지 않아도 됩니다)');
      this.busy = true;
      post('/auth/join', f)
        .then(r => { join.result = r; join.agreed = false; this.$router.push('/join/done'); })
        .catch(e => alert(e.message))
        .then(() => { this.busy = false; });
    }
  }
};
</script>
