<template>
  <div class="ctl">
    <div class="inline">
      <input type="text" :value="zip" placeholder="우편번호" readonly style="max-width:140px" />
      <button type="button" class="btn" @click="search">주소검색</button>
    </div>
    <input type="text" :value="addr" placeholder="주소 (주소검색을 눌러주세요)" readonly />
    <input type="text" :value="addrDetail" placeholder="상세주소" maxlength="200"
           @input="$emit('update:addrDetail', $event.target.value)" />
  </div>
</template>

<script>
import { openPostcode } from '../utils/postcode';

// 사용: <AddressFields :zip.sync="f.zip" :addr.sync="f.addr" :addrDetail.sync="f.addrDetail" />
export default {
  name: 'AddressFields',
  props: { zip: String, addr: String, addrDetail: String },
  methods: {
    search() {
      openPostcode(r => { this.$emit('update:zip', r.zip); this.$emit('update:addr', r.addr); });
    }
  }
};
</script>