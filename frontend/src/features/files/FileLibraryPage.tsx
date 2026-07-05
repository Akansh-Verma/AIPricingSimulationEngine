import { useEffect, useMemo, useState } from 'react'
import { Search, Trash2, FileText } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { Input } from '../../components/ui/input'
import { Button } from '../../components/ui/button'
import { getFiles } from '../dashboard/dashboard'
import type { FileMetadata } from '../../types'
import { toast } from 'sonner'

export function FileLibraryPage() {
  const [files, setFiles] = useState<FileMetadata[]>([])
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const role = localStorage.getItem('role') || 'ANALYST'

  useEffect(() => {
    getFiles(page, 8)
      .then((result) => setFiles(result.content))
      .catch(() => toast.error('Unable to load file library'))
      .finally(() => setLoading(false))
  }, [page])

  const filteredFiles = useMemo(() => {
    const term = query.toLowerCase()
    return files.filter((file) => file.fileName.toLowerCase().includes(term) || file.type.toLowerCase().includes(term))
  }, [files, query])

  return (
    <Card>
      <CardHeader>
        <CardTitle>File library</CardTitle>
        <div className="flex items-center gap-2">
          <div className="flex items-center gap-2 rounded-2xl border border-slate-200 bg-slate-50 px-3 py-2 dark:border-slate-800 dark:bg-slate-900">
            <Search size={16} />
            <Input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search files" className="w-48 border-0 bg-transparent p-0" />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        {loading ? (
          <div className="space-y-3">
            {[...Array(4)].map((_, index) => <div key={index} className="h-14 animate-pulse rounded-xl bg-slate-100 dark:bg-slate-800" />)}
          </div>
        ) : (
          <div className="space-y-3">
            {filteredFiles.map((file) => (
              <div key={file.id} className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-slate-200/70 bg-slate-50/80 px-3 py-3 dark:border-slate-800 dark:bg-slate-900/60">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slate-900 text-white dark:bg-slate-100 dark:text-slate-900">
                    <FileText size={16} />
                  </div>
                  <div>
                    <p className="font-medium">{file.fileName}</p>
                    <p className="text-sm text-slate-500">{file.type} · {file.rowCount ?? 0} rows · {file.uploadedAt?.slice(0, 10)}</p>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-700 dark:bg-slate-800 dark:text-slate-300">{file.status}</span>
                  {role === 'ADMIN' && <Button variant="ghost" className="p-2"><Trash2 size={16} /></Button>}
                </div>
              </div>
            ))}
          </div>
        )}

        <div className="mt-6 flex justify-between">
          <Button variant="outline" onClick={() => setPage((p) => Math.max(0, p - 1))} disabled={page === 0}>Previous</Button>
          <Button variant="outline" onClick={() => setPage((p) => p + 1)}>Next</Button>
        </div>
      </CardContent>
    </Card>
  )
}
