import { useMemo, useState } from 'react'
import { Filter, ArrowDownUp, Download } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { Button } from '../../components/ui/button'
import { Input } from '../../components/ui/input'

const rows = [
  { segmentId: 'SEG-401', field: 'Price', oldValue: '92.10', newValue: '98.25', changeType: 'NEW' },
  { segmentId: 'SEG-312', field: 'Margin', oldValue: '16.4%', newValue: '18.1%', changeType: 'CHANGED' },
  { segmentId: 'SEG-219', field: 'Volume', oldValue: '231', newValue: '180', changeType: 'REMOVED' },
]

export function ScenarioDetailsPage() {
  const [query, setQuery] = useState('')
  const filtered = useMemo(() => rows.filter((row) => row.segmentId.toLowerCase().includes(query.toLowerCase()) || row.field.toLowerCase().includes(query.toLowerCase())), [query])

  return (
    <Card>
      <CardHeader>
        <CardTitle>Scenario details</CardTitle>
        <div className="flex flex-wrap items-center gap-2">
          <div className="flex items-center gap-2 rounded-2xl border border-slate-200 bg-slate-50 px-3 py-2 dark:border-slate-800 dark:bg-slate-900">
            <Filter size={16} />
            <Input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Filter rows" className="w-40 border-0 bg-transparent p-0" />
          </div>
          <Button variant="outline" className="gap-2"><ArrowDownUp size={16} /> Sort</Button>
          <Button variant="outline" className="gap-2"><Download size={16} /> Export CSV</Button>
        </div>
      </CardHeader>
      <CardContent>
        <div className="overflow-hidden rounded-2xl border border-slate-200/70 dark:border-slate-800">
          <table className="min-w-full divide-y divide-slate-200 text-sm dark:divide-slate-800">
            <thead className="bg-slate-50 dark:bg-slate-900">
              <tr>
                <th className="px-3 py-3 text-left font-semibold">Segment</th>
                <th className="px-3 py-3 text-left font-semibold">Field</th>
                <th className="px-3 py-3 text-left font-semibold">Old</th>
                <th className="px-3 py-3 text-left font-semibold">New</th>
                <th className="px-3 py-3 text-left font-semibold">Change</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 bg-white dark:divide-slate-800 dark:bg-slate-950">
              {filtered.map((row) => (
                <tr key={row.segmentId}>
                  <td className="px-3 py-3">{row.segmentId}</td>
                  <td className="px-3 py-3">{row.field}</td>
                  <td className="px-3 py-3">{row.oldValue}</td>
                  <td className="px-3 py-3">{row.newValue}</td>
                  <td className="px-3 py-3"><span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-700 dark:bg-slate-800 dark:text-slate-300">{row.changeType}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </CardContent>
    </Card>
  )
}
