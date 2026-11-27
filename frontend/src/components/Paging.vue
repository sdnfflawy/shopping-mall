<template>
  <div v-if="last > 1" class="paging">
    <a :class="{ dis: page <= 1 }" @click="go(1)">《</a>
    <a :class="{ dis: page <= 1 }" @click="go(page - 1)">〈</a>
    <a v-for="p in pages" :key="p" :class="{ on: p === page }" @click="go(p)">{{ p }}</a>
    <a :class="{ dis: page >= last }" @click="go(page + 1)">〉</a>
    <a :class="{ dis: page >= last }" @click="go(last)">》</a>
  </div>
</template>

<script>
export default {
  name: 'Paging',
  props: { page: Number, size: Number, total: Number },
  computed: {
    last() { return Math.max(1, Math.ceil((this.total || 0) / (this.size || 1))); },
    pages() {
      const start = Math.max(1, Math.min(this.page - 2, this.last - 4));
      const end = Math.min(this.last, start + 4);
      const r = [];
      for (let i = start; i <= end; i++) r.push(i);
      return r;
    }
  },
  methods: {
    go(p) { if (p >= 1 && p <= this.last && p !== this.page) this.$emit('change', p); }
  }
};
</script>