import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'

const events = [
  { type: 'UPLOAD', title: 'Pricing file uploaded', detail: 'triad-q3.csv processed successfully', time: '08:15' },
  { type: 'COMPARE', title: 'Scenario compared', detail: 'Baseline vs current deltas generated', time: '10:22' },
  { type: 'VALIDATION_FAILED', title: 'Validation failure', detail: 'Header mismatch detected', time: '11:48' },
  { type: 'DELETE', title: 'File deleted', detail: 'Legacy pricing export removed', time: '14:05' },
]

export function AuditPage() {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Audit timeline</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {events.map((event) => (
            <div key={event.time} className="flex items-start gap-3 rounded-2xl border border-slate-200/70 bg-slate-50/80 p-3 dark:border-slate-800 dark:bg-slate-900/60">
              <div className="mt-1 h-2.5 w-2.5 rounded-full bg-slate-900 dark:bg-slate-100" />
              <div className="flex-1">
                <div className="flex items-center justify-between gap-3">
                  <p className="font-semibold">{event.title}</p>
                  <span className="text-sm text-slate-500">{event.time}</span>
                </div>
                <p className="mt-1 text-sm text-slate-500">{event.detail}</p>
              </div>
            </div>
          ))}
        </div>
      </CardContent>
    </Card>
  )
}
