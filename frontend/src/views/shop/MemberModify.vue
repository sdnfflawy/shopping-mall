<template>
  <div class="wrap" style="max-width:640px">
    <div class="card" v-if="f">
      <h2 class="title center">회원 정보 수정</h2>
      <div v-if="needRefund" class="tip" style="margin-bottom:14px">
        주문 취소/반품을 신청하려면 <b>환불계좌(은행, 계좌번호, 예금주)</b>를 먼저 입력해야 합니다.<br />
        아래 환불계좌를 입력하고 [회원정보수정]을 누르면 주문상세 화면으로 돌아갑니다.
      </div>
      <div class="form-row"><label class="lb">아이디</label><div class="ctl"><input :value="f.memberId" type="text" disabled /></div></div>
      <div class="form-row"><label class="lb">비밀번호<i class="req">*</i></label>
        <div class="ctl"><input v-model="f.password" type="password" maxlength="20" autocomplete="new-password" placeholder="비밀번호 입력 (변경하지 않으려면 기존 비밀번호)" /></div></div>
      <div class="form-row"><label class="lb">비밀번호 확인<i class="req">*</i></label>
        <div class="ctl"><input v-model="pw2" type="password" maxlength="20" autocomplete="new-password" />
          <span v-if="pw2 && f.password !== pw2" class="err">비밀번호가 일치하지 않습니다.</span></div></div>
      <div class="form-row"><label class="lb">이름</label><div class="ctl"><input :value="f.name" type="text" disabled /></div></div>
      <div class="form-row"><label class="lb">주소<i class="req">*</i></label>
        <AddressFields :zip.sync="f.zip" :addr.sync="f.addr" :addrDetail.sync="f.addrDetail" /></div>
      <div class="form-row"><label class="lb">휴대전화<i class="req">*</i></label>
        <div class="ctl"><input :value="f.phone" type="text" maxlength="13" @input="f.phone = fmtPhone($event.target.value)" /></div></div>
      <div class="form-row"><label class="lb">통신사<i class="req">*</i></label>
        <div class="radios"><label v-for="c in carriers" :key="c[0]"><input v-model="f.carrier" type="radio" :value="c[0]" /> {{ c[1] }}</label></div></div>
      <div class="form-row"><label class="lb">이메일</label><div class="ctl"><input v-model.trim="f.email" type="email" maxlength="100" placeholder="(선택)" /></div></div>

      <div class="form-row"><label class="lb">환불계좌은행</label>
        <div class="ctl"><select v-model="f.refundBank"><option value="">-- 은행 선택 --</option>
          <option v-for="b in banks" :key="b" :value="b">{{ b }}</option></select></div></div>
      <div class="form-row"><label class="lb">환불계좌번호</label>
        <div class="ctl"><input v-model.trim="f.refundAccount" type="text" maxlength="30" placeholder="숫자만 입력 ('-' 가능)" /></div></div>
      <div class="form-row"><label class="lb">예금주</label>
        <div class="ctl"><input v-model.trim="f.refundHolder" type="text" maxlength="50" placeholder="통장에 적힌 예금주 이름" />
          <span class="muted" style="font-size:12px">환불계좌는 선택 입력입니다. 주문 취소(입금 후)/반품 때 이 계좌로 환불됩니다. 이미 신청한 취소/반품은 신청 당시 계좌로 환불됩니다.</span></div></div>

      <div class="gap mt" style="justify-content:space-between">
        <button class="btn danger" @click="withdraw">회원탈퇴</button>
        <div class="gap">
          <router-link to="/" class="btn">취소</router-link>
          <button class="btn primary" :disabled="busy" @click="save">회원정보수정</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import AddressFields from '../../components/AddressFields.vue';
import { auth } from '../../store/auth';
import { get, put, post } from '../../api';
import { CARRIERS, REFUND_BANKS, fmtPhone, validPhone, validEmail, validPassword } from '../../utils/format';

export default {
  name: 'MemberModify',
  components: { AddressFields },
  data() { return { f: null, pw2: '', busy: false, carriers: CARRIERS, banks: REFUND_BANKS }; },
  computed: {
    // 주문상세에서 "환불계좌가 없습니다" 안내를 받고 넘어온 경우 ( /me/edit?redirect=/orders/주문번호 )
    redirect() { const r = this.$route.query.redirect; return r && r.charAt(0) === '/' ? r : ''; },
    needRefund() { return !!this.redirect; }
  },
  created() {
    get('/members/me').then(m => {
      this.f = Object.assign({}, m, {
        password: '', addrDetail: m.addrDetail || '', email: m.email || '',
        refundBank: m.refundBank || '', refundAccount: m.refundAccount || '',
        refundHolder: m.refundHolder || (m.refundBank ? '' : m.name)      // 처음 입력할 때는 이름을 미리 채워 둠
      });
    }).catch(e => { alert(e.message); this.$router.push('/'); });
  },
  methods: {
    fmtPhone,
    pwCheck() {
      if (!this.f.password || !this.pw2) { alert('비밀번호와 비밀번호 확인을 입력하세요.'); return false; }
      if (this.f.password !== this.pw2) { alert('비밀번호 확인이 일치하지 않습니다.'); return false; }
      return true;
    },
    save() {
      const f = this.f;
      if (!this.pwCheck()) return;
      if (!validPassword(f.password)) return alert('비밀번호는 영문과 숫자를 포함해 8~20자로 입력하세요.');
      if (!f.zip || !f.addr) return alert('주소검색으로 주소를 입력하세요.');
      if (!validPhone(f.phone)) return alert('휴대전화 번호를 올바르게 입력하세요.');
      if (!f.carrier) return alert('통신사를 선택하세요.');
      if (f.email && !validEmail(f.email)) return alert('이메일 형식이 올바르지 않습니다.');
      // 환불계좌: 하나라도 입력했다면 셋 다 필요. (예금주는 이름이 미리 채워져 있으므로 은행/계좌 기준으로 판단)
      if (f.refundBank || f.refundAccount) {
        if (!f.refundBank) return alert('환불계좌 은행을 선택하세요.');
        if (!/^[0-9-]+$/.test(f.refundAccount) || f.refundAccount.replace(/-/g, '').length < 8) return alert('환불계좌 번호를 숫자로 올바르게 입력하세요. (8자리 이상)');
        if (!f.refundHolder) return alert('예금주를 입력하세요.');
      } else if (this.needRefund) {
        return alert('환불계좌 은행, 계좌번호, 예금주를 입력하세요.');
      }
      const body = Object.assign({}, f, f.refundBank || f.refundAccount ? {} : { refundHolder: '' });
      this.busy = true;
      put('/members/me', body).then(() => { alert('회원 정보가 수정되었습니다.'); this.$router.push(this.redirect || '/'); })
        .catch(e => alert(e.message)).then(() => { this.busy = false; });
    },
    withdraw() {
      if (!this.pwCheck()) return;
      if (!confirm('정말 탈퇴하시겠습니까?')) return;
      post('/members/me/withdraw', { password: this.f.password })
        .then(() => { alert('탈퇴되었습니다.'); auth.user = null; this.$router.push('/'); })
        .catch(e => alert(e.message));
    }
  }
};
</script>
