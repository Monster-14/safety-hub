export function formatTime(value: string | null | undefined) {
  if (!value) return ''
  return value.replace('T', ' ').slice(0, 16)
}

export const statusLabel: Record<string, string> = {
  DRAFT: '草稿',
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已退回',
  SUPERSEDED: '已替换'
}

export const visibilityLabel: Record<string, string> = {
  PUBLIC: '公开',
  GROUP: '仅课题组成员可见'
}

export const resourceCategoryLabel: Record<string, string> = {
  SOFTWARE: '软件',
  TUTORIAL: '教程',
  PAPER_TEMPLATE: '论文模板',
  DRAWING_TEMPLATE: '绘图模板',
  SCRIPT: '脚本',
  DATASET: '数据集'
}

export const directionArt: Record<string, string> = {
  management: '企业安全生产 / 区域风险评估',
  people: '乘客应激 / 人因工程',
  transit: '水灾风险 / 脆弱性评估',
  construction: '施工安全 / VR 技术'
}
