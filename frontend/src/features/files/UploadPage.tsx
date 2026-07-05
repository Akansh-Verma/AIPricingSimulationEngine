import { useState } from 'react'
import { UploadCloud, CheckCircle2, AlertCircle } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { Button } from '../../components/ui/button'
import { Input } from '../../components/ui/input'
import { uploadFile } from './files'
import { toast } from 'sonner'

export function UploadPage() {
  const [file, setFile] = useState<File | null>(null)
  const [fileType, setFileType] = useState('TRIAD')
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState<string | null>(null)

  async function submit(event: React.FormEvent) {
    event.preventDefault()
    if (!file) {
      toast.error('Choose a CSV file first')
      return
    }

    setLoading(true)
    try {
      const response = await uploadFile(file, fileType, undefined, undefined, localStorage.getItem('role') || 'ANALYST')
      setMessage(`Uploaded ${response.fileName} successfully.`)
      toast.success('Upload completed')
    } catch {
      setMessage('Upload failed. Check validation errors and try again.')
      toast.error('Upload failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="grid gap-6 lg:grid-cols-[0.95fr_0.95fr]">
      <Card>
        <CardHeader>
          <CardTitle>Upload pricing file</CardTitle>
        </CardHeader>
        <CardContent>
          <form onSubmit={submit} className="space-y-4">
            <label className="block text-sm text-slate-600 dark:text-slate-300">
              File type
              <select value={fileType} onChange={(e) => setFileType(e.target.value)} className="mt-2 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-800 dark:bg-slate-900">
                <option value="TRIAD">TRIAD</option>
                <option value="PRF">PRF</option>
              </select>
            </label>
            <label className="block text-sm text-slate-600 dark:text-slate-300">
              CSV file
              <Input type="file" accept=".csv" onChange={(e) => setFile(e.target.files?.[0] || null)} className="mt-2 border-dashed px-3 py-8" />
            </label>
            <Button type="submit" className="w-full" disabled={loading}>{loading ? 'Uploading…' : 'Upload file'}</Button>
          </form>
          {message && (
            <div className={`mt-4 flex items-center gap-2 rounded-2xl border px-3 py-3 text-sm ${message.includes('successfully') ? 'border-emerald-200 bg-emerald-50 text-emerald-700 dark:border-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-300' : 'border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-900 dark:bg-amber-950/40 dark:text-amber-300'}`}>
              {message.includes('successfully') ? <CheckCircle2 size={16} /> : <AlertCircle size={16} />}
              {message}
            </div>
          )}
        </CardContent>
      </Card>
      <Card>
        <CardHeader>
          <CardTitle>Recent upload history</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-3">
            {['triad-q3.csv', 'prf-q2.csv'].map((name) => (
              <div key={name} className="flex items-center justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 px-3 py-3 dark:border-slate-800 dark:bg-slate-900/60">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-slate-900 text-white dark:bg-slate-100 dark:text-slate-900">
                    <UploadCloud size={16} />
                  </div>
                  <div>
                    <p className="font-medium">{name}</p>
                    <p className="text-sm text-slate-500">Validated and accepted</p>
                  </div>
                </div>
                <span className="text-sm text-slate-500">Completed</span>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
