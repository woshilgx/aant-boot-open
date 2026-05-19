<script lang="ts" setup>
import { Fallback } from '@vben/common-ui';
import { preferences } from '@vben/preferences';

defineOptions({ name: 'Fallback404Demo' });
</script>

<template>
  <Fallback status="404" :home-path="preferences.app.defaultHomePath" />
</template>
