export interface Page<T> {
  page: number
  size: number
  total: number
  records: T[]
}

export interface UserView {
  id: number
  username: string
  displayName: string
  role: 'MEMBER' | 'ADMIN'
  email: string | null
  bio: string | null
  enabled: boolean
}

export interface PostCard {
  id: number
  title: string
  summary: string
  visibility: string
  authorName: string
  categoryName: string | null
  tags: string[]
  publishedAt: string | null
}

export interface FileSummary {
  id: number
  name: string
  contentType: string
  size: number
  purpose: string
}

export interface PostDetail extends PostCard {
  revisionId: number
  contentMd: string
  status: string
  reviewNote: string | null
  authorId: number
  categoryId: number | null
  attachments: FileSummary[]
  showingPublished: boolean
  updatedAt: string | null
}

export interface MineCard {
  id: number
  title?: string
  name?: string
  status: string
  visibility: string
  reviewNote: string | null
  published: boolean
  updatedAt: string | null
}

export interface ResourceCard {
  id: number
  name: string
  summary: string
  category: string
  versionLabel: string | null
  platform: string | null
  visibility: string
  publishedAt: string | null
  authorName: string
}

export interface ResourceDetail {
  id: number
  revisionId: number
  name: string
  summary: string
  category: string
  versionLabel: string | null
  platform: string | null
  sourceNote: string | null
  descriptionMd: string
  externalUrl: string | null
  visibility: string
  status: string
  reviewNote: string | null
  authorName: string
  authorId: number
  file: FileSummary | null
  showingPublished: boolean
  publishedAt: string | null
}

export interface Direction {
  id: number
  code: string
  name: string
  summary: string
  description: string
  projects: Project[]
}

export interface Project {
  id: number
  directionId: number
  title: string
  summary: string
  published: boolean
  sortOrder: number
}

export interface Member {
  id: number
  name: string
  title: string | null
  organization: string | null
  groupType: string
  bio: string | null
  researchInterests: string | null
  email: string | null
  photoFileId: number | null
}

export interface Publication {
  id: number
  title: string
  authors: string
  venue: string | null
  pubYear: number
  pubType: string | null
  doi: string | null
  url: string | null
  featured: boolean
  published: boolean
}

export interface Category {
  id: number
  name: string
  sortOrder: number
}

export interface HomeView {
  intro: string
  footerNote: string
  directions: Direction[]
  advisor: Member | null
  featuredPosts: PostCard[]
  latestPosts: PostCard[]
  publications: Publication[]
  resources: ResourceCard[]
}

export interface ApiError {
  code: number
  msg: string
}
