import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { Activity, DatabaseZap, PackageCheck, Globe2 } from 'lucide-react'

export function HealthPage() {
  return (
    <div className="grid gap-6 lg:grid-cols-2">
      <Card>
        <CardHeader>
          <CardTitle>Service health</CardTitle>
        </CardHeader>
        <CardContent className="space-y-3 text-sm text-slate-600 dark:text-slate-300">
          <div className="flex items-center justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 p-3 dark:border-slate-800 dark:bg-slate-900/60"><span className="flex items-center gap-2"><Activity size={16} />Service</span><span className="font-semibold text-emerald-600">Online</span></div>
          <div className="flex items-center justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 p-3 dark:border-slate-800 dark:bg-slate-900/60"><span className="flex items-center gap-2"><DatabaseZap size={16} />Database</span><span className="font-semibold">Healthy</span></div>
          <div className="flex items-center justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 p-3 dark:border-slate-800 dark:bg-slate-900/60"><span className="flex items-center gap-2"><PackageCheck size={16} />Version</span><span className="font-semibold">v1.0.0</span></div>
          <div className="flex items-center justify-between rounded-2xl border border-slate-200/70 bg-slate-50/80 p-3 dark:border-slate-800 dark:bg-slate-900/60"><span className="flex items-center gap-2"><Globe2 size={16} />Environment</span><span className="font-semibold">Local</span></div>
        </CardContent>
      </Card>
      <Card>
        <CardHeader>
          <CardTitle>Operational notes</CardTitle>
        </CardHeader>
        <CardContent>
          <p className="text-sm text-slate-600 dark:text-slate-300">The ingestion service is running on port 8080 and the comparison service is healthy. The UI is wired for secure token-based access and future audit expansion.</p>
        </CardContent>
      </Card>
    </div>
  )
}
