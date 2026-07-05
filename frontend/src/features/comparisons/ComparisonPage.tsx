import { useMemo, useState } from 'react'
import { ArrowRightLeft, TrendingUp } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { Input } from '../../components/ui/input'

const mockSegments = [
  { segmentId: 'SEG-401', changeType: 'NEW', field: 'Price', oldValue: '-', newValue: '98.25', percentChange: 12.6 },
  { segmentId: 'SEG-312', changeType: 'CHANGED', field: 'Margin', oldValue: '16.4%', newValue: '18.1%', percentChange: 10.4 },
  { segmentId: 'SEG-219', changeType: 'REMOVED', field: 'Volume', oldValue: '231', newValue: '-', percentChange: -22.7 },
]

export function ComparisonPage() {
  const [query, setQuery] = useState('')
  const filtered = useMemo(() => mockSegments.filter((segment) => segment.segmentId.toLowerCase().includes(query.toLowerCase())), [query])

  return (
    <div className="space-y-6">
      <div className="grid gap-4 md:grid-cols-3">
        {[
          { label: 'New segments', value: '24', tone: 'text-emerald-600' },
          { label: 'Removed segments', value: '8', tone: 'text-amber-600' },
          { label: 'Changed segments', value: '61', tone: 'text-sky-600' },
        ].map((item) => (
          <Card key={item.label}>
            <CardContent className="flex items-center justify-between">
              <div>
                <p className="text-sm text-slate-500">{item.label}</p>
                <p className="text-2xl font-semibold">{item.value}</p>
              </div>
              <TrendingUp className={item.tone} size={24} />
            </CardContent>
          </Card>
        ))}
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Scenario comparison</CardTitle>
          <div className="flex items-center gap-2 rounded-2xl border border-slate-200 bg-slate-50 px-3 py-2 dark:border-slate-800 dark:bg-slate-900">
            <Input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search segment" className="w-48 border-0 bg-transparent p-0" />
          </div>
        </CardHeader>
        <CardContent>
          <div className="mb-4 grid gap-3 rounded-2xl border border-slate-200/70 bg-slate-50/80 p-3 md:grid-cols-2 dark:border-slate-800 dark:bg-slate-900/60">
            <div className="rounded-xl bg-white p-3 shadow-sm dark:bg-slate-950">
              <p className="text-sm text-slate-500">Baseline snapshot</p>
              <p className="mt-1 font-semibold">Q2-2026 Pricing File</p>
            </div>
            <div className="rounded-xl bg-white p-3 shadow-sm dark:bg-slate-950">
              <p className="text-sm text-slate-500">Current snapshot</p>
              <p className="mt-1 font-semibold">Q3-2026 Pricing File</p>
            </div>
          </div>
          <div className="space-y-3">
            {filtered.map((segment) => (
              <div key={segment.segmentId} className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-slate-200/70 bg-white/80 px-3 py-3 shadow-sm dark:border-slate-800 dark:bg-slate-950/70">
                <div>
                  <p className="font-semibold">{segment.segmentId}</p>
                  <p className="text-sm text-slate-500">{segment.field}</p>
                </div>
                <div className="flex items-center gap-2 text-sm text-slate-500">
                  <span>{segment.oldValue}</span>
                  <ArrowRightLeft size={16} />
                  <span>{segment.newValue}</span>
                </div>
                <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-700 dark:bg-slate-800 dark:text-slate-300">{segment.changeType}</span>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
