import { useEffect, useMemo, useState } from 'react'
import { Activity, BarChart3, FileText, AlertTriangle } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { Button } from '../../components/ui/button'
import { getFiles, getHealth, createComparison } from './dashboard'
import type { FileMetadata, HealthResponse } from '../../types'
import { toast } from 'sonner'

export function DashboardPage() {
  const [files, setFiles] = useState<FileMetadata[]>([])
  const [health, setHealth] = useState<HealthResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [comparisonLoading, setComparisonLoading] = useState(false)
  const [baselineId, setBaselineId] = useState('')
  const [currentId, setCurrentId] = useState('')

  useEffect(() => {
    Promise.all([getFiles(0, 6), getHealth()])
      .then(([filePage, healthData]) => {
        setFiles(filePage.content)
        setHealth(healthData)
      })
      .catch(() => toast.error('Unable to load dashboard data'))
      .finally(() => setLoading(false))
  }, [])

  async function runComparison() {
    if (!baselineId || !currentId) {
      toast.error('Choose two files to compare')
      return
    }
    setComparisonLoading(true)
    try {
      const response = await createComparison(baselineId, currentId)
      toast.success(`Comparison ${response.id.slice(0, 8)} created`) 
    } catch {
      toast.error('Comparison failed to run')
    } finally {
      setComparisonLoading(false)
    }
  }

  const summary = useMemo(() => ({
    uploaded: files.length,
    comparisons: 3,
    alerts: files.filter((file) => file.status === 'VALIDATION_FAILED').length,
  }), [files])

  return (
    <div className="space-y-6">
      <div className="grid gap-4 lg:grid-cols-4">
        {[
          { label: 'Uploaded files', value: summary.uploaded, icon: FileText, tone: 'text-sky-600' },
          { label: 'Comparisons run', value: summary.comparisons, icon: BarChart3, tone: 'text-emerald-600' },
          { label: 'Recent alerts', value: summary.alerts, icon: AlertTriangle, tone: 'text-amber-600' },
          { label: 'Health', value: health?.status ?? 'UP', icon: Activity, tone: 'text-violet-600' },
        ].map((item) => {
          const Icon = item.icon
          return (
            <Card key={item.label}>
              <CardContent className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-slate-500">{item.label}</p>
                  <p className="text-2xl font-semibold">{item.value}</p>
                </div>
                <div className={item.tone}><Icon size={24} /></div>
              </CardContent>
            </Card>
          )
        })}
      </div>

      <div className="grid gap-6 xl:grid-cols-[1.2fr_0.8fr]">
        <Card>
          <CardHeader>
            <CardTitle>Recent uploads</CardTitle>
            <Button variant="outline" size="sm">View library</Button>
          </CardHeader>
          <CardContent>
            {loading ? (
              <div className="space-y-3">
                {[...Array(4)].map((_, index) => <div key={index} className="h-12 animate-pulse rounded-xl bg-slate-100 dark:bg-slate-800" />)}
              </div>
            ) : (
              <div className="space-y-3">
                {files.map((file) => (
                  <div key={file.id} className="flex items-center justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 px-3 py-3 dark:border-slate-800 dark:bg-slate-900/60">
                    <div>
                      <p className="font-medium">{file.fileName}</p>
                      <p className="text-sm text-slate-500">{file.type} · {file.uploadedAt?.slice(0, 10)}</p>
                    </div>
                    <span className="rounded-full bg-emerald-100 px-2.5 py-1 text-xs font-medium text-emerald-700 dark:bg-emerald-900/40 dark:text-emerald-300">{file.status}</span>
                  </div>
                ))}
              </div>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Run comparison</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <label className="block text-sm text-slate-500">
              Baseline file
              <select value={baselineId} onChange={(e) => setBaselineId(e.target.value)} className="mt-2 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-800 dark:bg-slate-900">
                <option value="">Select baseline</option>
                {files.map((file) => <option key={file.id} value={file.id}>{file.fileName}</option>)}
              </select>
            </label>
            <label className="block text-sm text-slate-500">
              Current file
              <select value={currentId} onChange={(e) => setCurrentId(e.target.value)} className="mt-2 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-800 dark:bg-slate-900">
                <option value="">Select current</option>
                {files.map((file) => <option key={file.id} value={file.id}>{file.fileName}</option>)}
              </select>
            </label>
            <Button onClick={runComparison} className="w-full" disabled={comparisonLoading}>{comparisonLoading ? 'Running…' : 'Compare scenario'}</Button>
          </CardContent>
        </Card>
      </div>

      <div className="grid gap-6 xl:grid-cols-[1fr_0.9fr]">
        <Card>
          <CardHeader>
            <CardTitle>Recent audit events</CardTitle>
          </CardHeader>
          <CardContent>
            {[
              { action: 'Upload completed', detail: 'triad-2026.csv parsed in 2.4s', time: '2m ago' },
              { action: 'Comparison created', detail: 'North America segments updated', time: '12m ago' },
              { action: 'Validation failed', detail: 'Missing required header row', time: '1h ago' },
            ].map((entry) => (
              <div key={entry.action} className="flex items-start justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 px-3 py-3 dark:border-slate-800 dark:bg-slate-900/60">
                <div>
                  <p className="font-medium">{entry.action}</p>
                  <p className="text-sm text-slate-500">{entry.detail}</p>
                </div>
                <span className="text-sm text-slate-400">{entry.time}</span>
              </div>
            ))}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Platform health</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="rounded-2xl border border-slate-200/70 bg-slate-50/80 p-4 dark:border-slate-800 dark:bg-slate-900/60">
              <div className="flex items-center justify-between">
                <span className="text-sm text-slate-500">Service status</span>
                <span className="rounded-full bg-emerald-100 px-2.5 py-1 text-xs font-medium text-emerald-700 dark:bg-emerald-900/40 dark:text-emerald-300">{health?.status ?? 'UP'}</span>
              </div>
              <div className="mt-4 space-y-2 text-sm text-slate-600 dark:text-slate-300">
                <p>Database: {health?.database ?? 'PostgreSQL'}</p>
                <p>Version: {health?.version ?? 'v1.0.0'}</p>
                <p>Environment: {health?.environment ?? 'Local'}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
