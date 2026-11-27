<template>
  <div class="wrap" style="max-width:800px">
    <div class="card"><h2 class="title">{{ title }}</h2><div class="pre">{{ body }}</div></div>
  </div>
</template>

<script>
import { TERMS, PRIVACY, GUIDE } from '../../utils/terms';

export default {
  name: 'StaticPage',
  props: { kind: String },
  computed: {
    title() { return { terms: '이용약관', privacy: '개인정보처리방침', guide: '이용안내' }[this.kind]; },
    body() { return { terms: TERMS, privacy: PRIVACY, guide: GUIDE }[this.kind]; }
  }
};
</script>