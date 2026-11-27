<template>
  <div class="steps">
    <span :class="{ on: current === 1 }">1. 약관동의</span> &gt;
    <span :class="{ on: current === 2 }">2. 정보입력</span> &gt;
    <span :class="{ on: current === 3 }">3. 가입완료</span>
  </div>
</template>

<script>
export default { name: 'Steps', props: { current: Number } };
</script>