<template>
  <div>
    <div class="gap" style="margin-bottom:14px">
      <h2 class="title" style="margin:0">메인 배너 관리</h2><span class="spacer"></span>
      <button class="btn primary" :disabled="list.length >= max" @click="openNew">배너 추가</button>
    </div>

    <div class="tip" style="margin-bottom:14px">
      <b>배너 이미지 크기</b> : 가로 <b>1100px × 세로 360px</b> (약 3:1)로 만들어 올려 주세요. 더 선명하게 보이려면 2배(2200×720px)도 좋습니다.<br />
      배너 이미지는 영역을 꽉 채워서 보여주기 때문에, 비율이 다르면 위아래 또는 좌우가 잘릴 수 있습니다.<br />
      jpg / png / gif / webp, 5MB 이하 · 배너는 최대 {{ max }}개까지 등록할 수 있고, <b>"사용"으로 체크된 배너만</b> 쇼핑몰 메인에 순서대로 보입니다.
    </div>

    <div class="card gap" style="padding:14px 18px">
      <b>자동 전환 시간</b>
      <input v-model.number="seconds" type="number" min="3" max="20" style="width:80px" /> 초
      <button class="btn sm" @click="saveSeconds">저장</button>
      <span class="spacer"></span>
      <span class="muted">등록 {{ list.length }}개 / 최대 {{ max }}개 · 쇼핑몰에 보이는 배너 {{ activeCount }}개</span>
    </div>

    <table class="tbl">
      <thead><tr><th style="width:90px">순서</th><th style="width:250px">미리보기</th><th class="left">문구 / 링크</th><th style="width:70px">사용</th><th style="width:130px">관리</th></tr></thead>
      <tbody>
        <tr v-for="(b, i) in list" :key="b.bannerId">
          <td>
            <button class="btn sm" :disabled="i === 0" @click="move(i, -1)">▲</button>
            <button class="btn sm" :disabled="i === list.length - 1" @click="move(i, 1)">▼</button>
            <div class="muted" style="margin-top:4px">{{ i + 1 }}번째</div>
          </td>
          <td><div class="pv" :style="{ backgroundImage: 'url(' + b.imagePath + ')' }"></div></td>
          <td class="left">
            <div>{{ b.title || '(문구 없음)' }}</div>
            <div class="muted" style="font-size:12px;word-break:break-all">{{ b.linkUrl || '(링크 없음)' }}</div>
          </td>
          <td><input type="checkbox" :checked="b.activeYn === 'Y'" @change="toggle(b, $event.target.checked)" /></td>
          <td><button class="btn sm" @click="openEdit(b)">수정</button> <button class="btn sm danger" @click="remove(b)">삭제</button></td>
        </tr>
        <tr v-if="!list.length"><td colspan="5" class="empty">등록된 배너가 없습니다. 등록하기 전까지는 쇼핑몰 메인에 기본 화면(쇼핑몰 이름)이 표시됩니다.</td></tr>
      </tbody>
    </table>

    <Modal v-if="f" :title="f.bannerId ? '배너 수정' : '배너 추가'" width="640px" @close="f = null">
      <div class="tip" style="margin-bottom:14px">
        권장 크기 <b>1100×360px</b> (가로×세로). 아래 미리보기는 쇼핑몰 메인에서 보이는 모양(비율)과 같습니다.
      </div>
      <div class="gap">
        <input ref="file" type="file" accept="image/*" style="display:none" @change="pick" />
        <button class="btn" @click="$refs.file.click()">{{ f.imagePath ? '이미지 변경' : '이미지 올리기' }}</button>
        <span class="muted">{{ note }}</span>
      </div>
      <div class="pv big" :style="f.imagePath ? { backgroundImage: 'url(' + f.imagePath + ')' } : {}">
        <span v-if="!f.imagePath">미리보기 (1100×360)</span>
      </div>
      <div class="form-row"><label class="lb">배너 문구</label><div class="ctl"><input v-model.trim="f.title" type="text" maxlength="100" placeholder="(선택) 배너 아래쪽에 표시할 문구" /></div></div>
      <div class="form-row"><label class="lb">클릭 시 이동</label>
        <div class="ctl"><input v-model.trim="f.linkUrl" type="text" maxlength="300" placeholder="(선택) 예: /products/1  또는  https://example.com" />
          <span class="muted" style="font-size:12px">상품 페이지로 보내려면 /products/상품번호 (상품 상세 화면 주소 끝의 숫자). 비워두면 클릭해도 이동하지 않습니다.</span></div></div>
      <div class="form-row"><label class="lb">사용 여부</label><div class="ctl"><label><input v-model="f.active" type="checkbox" /> 쇼핑몰 메인에 표시</label></div></div>
      <template slot="footer"><button class="btn primary" @click="save">저장</button><button class="btn" @click="f = null">취소</button></template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import { get, post, put, upload } from '../../api';
import { readSize, bannerNote } from '../../utils/imageInfo';

export default {
  name: 'AdminBanners',
  components: { Modal },
  data() { return { list: [], max: 10, seconds: 4, f: null, note: '' }; },
  computed: { activeCount() { return this.list.filter(b => b.activeYn === 'Y').length; } },
  created() { this.load(); },
  methods: {
    load() { get('/admin/banners').then(d => { this.list = d.list; this.max = d.max; this.seconds = d.seconds; }).catch(e => alert(e.message)); },
    saveSeconds() {
      if (!this.seconds || this.seconds < 3 || this.seconds > 20) return alert('자동 전환 시간은 3~20초로 입력하세요.');
      post('/admin/banners/seconds', { seconds: this.seconds }).then(() => alert('저장되었습니다.')).catch(e => alert(e.message));
    },
    openNew() { this.note = ''; this.f = { title: '', linkUrl: '', imagePath: '', active: true }; },
    openEdit(b) { this.note = ''; this.f = { bannerId: b.bannerId, title: b.title || '', linkUrl: b.linkUrl || '', imagePath: b.imagePath, active: b.activeYn === 'Y' }; },
    pick(e) {
      const file = e.target.files[0]; e.target.value = '';
      if (!file) return;
      readSize(file).then(sz => { this.note = bannerNote(sz); });
      upload(file).then(u => { this.f.imagePath = u; }).catch(err => alert(err.message));
    },
    save() {
      const f = this.f;
      if (!f.imagePath) return alert('배너 이미지를 올려주세요.');
      const body = { imagePath: f.imagePath, title: f.title, linkUrl: f.linkUrl, activeYn: f.active ? 'Y' : 'N' };
      const req = f.bannerId ? put('/admin/banners/' + f.bannerId, body) : post('/admin/banners', body);
      req.then(() => { this.f = null; this.load(); }).catch(e => alert(e.message));
    },
    toggle(b, on) {
      put('/admin/banners/' + b.bannerId, { imagePath: b.imagePath, title: b.title, linkUrl: b.linkUrl, activeYn: on ? 'Y' : 'N' })
        .then(() => this.load()).catch(e => { alert(e.message); this.load(); });
    },
    move(i, d) {
      const ids = this.list.map(b => b.bannerId);
      const t = ids[i + d]; ids[i + d] = ids[i]; ids[i] = t;
      post('/admin/banners/order', { ids }).then(() => this.load()).catch(e => alert(e.message));
    },
    remove(b) {
      if (!confirm('이 배너를 삭제하시겠습니까?')) return;
      post('/admin/banners/' + b.bannerId + '/delete').then(() => this.load()).catch(e => alert(e.message));
    }
  }
};
</script>

<style scoped>
.pv { width: 100%; aspect-ratio: 1100 / 360; background: #e9edf5 center / cover no-repeat; border-radius: 6px; display: flex; align-items: center; justify-content: center; color: #9aa5bd; font-size: 13px; }
.pv.big { margin: 14px 0; }
</style>
