<script setup lang="ts">
import { ARCH } from '../content'
</script>

<template>
  <section id="arch" class="band band--mist">
    <div class="wrap">
      <h2 class="display">{{ ARCH.title }}</h2>
      <p class="lede">{{ ARCH.lead }}</p>
      <ol class="layers">
        <li v-for="(layer, index) in ARCH.layers" :key="layer.n">
          <article class="card layer">
            <span class="layer__n mono">{{ layer.n }}</span>
            <div>
              <h3>
                {{ layer.name }}
                <code>{{ layer.en }}</code>
              </h3>
              <p>{{ layer.body }}</p>
              <ul class="chips">
                <li v-for="item in layer.items" :key="item">{{ item }}</li>
              </ul>
            </div>
          </article>
          <p v-if="index < ARCH.layers.length - 1" class="arrow" aria-hidden="true">↓</p>
        </li>
      </ol>
      <div class="api">
        <p class="api__title">{{ ARCH.api.title }}</p>
        <p class="api__body">{{ ARCH.api.body }}</p>
        <table>
          <tbody>
            <tr v-for="row in ARCH.api.rows" :key="row.prefix">
              <th scope="row"><code>{{ row.prefix }}</code></th>
              <td><code>{{ row.pkg }}</code></td>
              <td>{{ row.user }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<style scoped>
.layers {
  display: grid;
  gap: 0;
  padding: 0;
  margin: 0;
  list-style: none;
}

.layer {
  display: grid;
  grid-template-columns: 52px 1fr;
  gap: 8px;
  align-items: start;
  padding: 16px 18px;
}

.layer__n {
  color: var(--km-accent-dk);
  font-size: 20px;
  font-weight: 700;
  line-height: 1.2;
}

h3 {
  margin: 0 0 6px;
  color: var(--km-text);
  font-size: 16px;
  font-weight: 700;
}

h3 code {
  margin-left: 8px;
  color: var(--km-primary-dk);
  font-size: 12px;
  font-weight: 500;
}

p {
  margin: 0;
  color: var(--km-text-2);
  font-size: 14px;
  line-height: 1.75;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 0;
  margin: 10px 0 0;
  list-style: none;
}

.chips li {
  padding: 3px 8px;
  border: 1px solid var(--km-divider);
  border-radius: 999px;
  color: var(--km-primary-dk);
  font-family: var(--km-mono);
  font-size: 11px;
  background: var(--km-primary-lt);
}

.arrow {
  padding: 6px 0 6px 22px;
  color: var(--km-accent-dk);
  font-family: var(--km-mono);
  font-size: 12px;
}

.api {
  margin-top: 36px;
}

.api__title {
  margin: 0 0 6px;
  color: var(--km-text);
  font-family: var(--km-display);
  font-size: 22px;
  font-weight: 700;
}

.api__body {
  margin: 0 0 14px;
  color: var(--km-text-2);
  font-size: 14px;
}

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
  padding: 12px 16px;
  border-bottom: 1px solid var(--km-divider);
  font-size: 13px;
  line-height: 1.6;
  text-align: left;
  vertical-align: top;
}

tr:last-child th,
tr:last-child td {
  border-bottom: 0;
}

th {
  width: 12em;
  color: var(--km-primary-dk);
  font-weight: 700;
  background: var(--km-primary-lt);
}

td code,
th code {
  color: var(--km-primary-dk);
  font-size: 12px;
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
