<script setup lang="ts">
import { STACK } from '../content'
</script>

<template>
  <section id="stack" class="band band--mist">
    <div class="wrap">
      <h2 class="display">{{ STACK.title }}</h2>
      <p class="lede">{{ STACK.lead }}</p>
      <table>
        <tbody>
          <tr v-for="row in STACK.rows" :key="row.title">
            <th scope="row">{{ row.title }}</th>
            <td>{{ row.body }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<style scoped>
table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
  background: var(--km-surface);
  border: 1px solid var(--km-divider);
  border-radius: var(--km-radius);
  overflow: hidden;
}

th,
td {
  padding: 14px 18px;
  border-bottom: 1px solid var(--km-divider);
  font-size: 14px;
  line-height: 1.6;
  text-align: left;
  vertical-align: top;
}

tr:last-child th,
tr:last-child td {
  border-bottom: 0;
}

th {
  width: 9em;
  color: var(--km-primary-dk);
  font-weight: 700;
  background: var(--km-primary-lt);
}

td {
  color: var(--km-text);
}

@media (max-width: 640px) {
  th,
  td {
    display: block;
    width: auto;
  }

  th {
    padding-bottom: 0;
    border-bottom: 0;
    background: transparent;
  }
}
</style>
