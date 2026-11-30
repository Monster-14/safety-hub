<template>
  <svg class="metro-svg" viewBox="0 0 760 520" role="img" aria-label="城市轨道交通区间剖面示意">
    <rect width="760" height="520" fill="#12162b" />
    <g fill="none" stroke="#2c345c" stroke-width="1">
      <path d="M20 20h720M20 500h720M20 20v480M740 20v480" />
      <path d="M20 44h12M20 476h12M728 44h12M728 476h12" />
    </g>

    <path d="M118 78h524v78c-78-22-164-28-262-28s-184 6-262 28z" fill="#181e36" />
    <g fill="none" stroke="#313a66" stroke-width="1">
      <path d="M150 96h460" />
      <path d="M176 114h408" />
    </g>

    <path
      d="M168 270c0-104 86-146 212-146s212 42 212 146v78c0 46-78 70-212 70s-212-24-212-70z"
      fill="#0c1022"
      stroke="#c5cbf0"
      stroke-width="1.6"
    />

    <path d="M188 334h72v18h-72z" fill="#1a2142" stroke="#9aa3d4" stroke-width="1" />
    <path d="M188 348h72" stroke="#5955d9" stroke-width="2" />

    <g stroke="#6e78ae" stroke-width="1">
      <path d="M300 340v20M332 340v20M364 340v20M396 340v20M428 340v20M460 340v20M492 340v20" />
    </g>
    <g fill="none" stroke="#e4e7f8" stroke-width="1.5">
      <path d="M286 346h250" />
      <path d="M286 356h250" />
    </g>

    <path d="M304 286h164a8 8 0 0 1 8 8v42h-180v-42a8 8 0 0 1 8-8z" fill="#1b2344" stroke="#e7e9f8" stroke-width="1.4" />
    <path d="M318 300h16M344 300h16M400 300h16M452 300h16" stroke="#9aa3d8" stroke-width="7" />
    <rect x="370" y="314" width="14" height="22" fill="#5955d9" />
    <rect x="424" y="314" width="14" height="22" fill="#5955d9" />

    <path class="water" d="M132 456h496" fill="none" stroke="#9aa4ff" stroke-width="1.5" stroke-dasharray="5 7" />
    <path d="M132 448v16M628 448v16" stroke="#9aa4ff" stroke-width="1" />

    <g fill="#d7dcf4" font-size="20" font-family="Segoe UI, Microsoft YaHei, sans-serif">
      <text x="380" y="62" text-anchor="middle">拱顶</text>
      <text x="516" y="304">客室</text>
      <text x="28" y="322">疏散平台</text>
      <text x="380" y="398" text-anchor="middle">轨行区</text>
      <text x="636" y="448">地下水位</text>
    </g>
    <g fill="none" stroke="#8b93c8" stroke-width="1.25">
      <path d="M380 70v54" />
      <path d="M112 316h76" />
      <path d="M476 300h36" />
    </g>
  </svg>
</template>

<style scoped>
.water {
  animation: seep 8s linear infinite;
}
@keyframes seep {
  to { stroke-dashoffset: -48; }
}
@media (prefers-reduced-motion: reduce) {
  .water { animation: none; }
}
</style>
