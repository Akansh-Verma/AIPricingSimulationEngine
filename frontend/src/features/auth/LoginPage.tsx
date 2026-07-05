import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { KeyRound, ShieldCheck } from 'lucide-react'
import { Button } from '../../components/ui/button'
import { Input } from '../../components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '../../components/ui/card'
import { login, decodeRole } from './auth'
import { toast } from 'sonner'

export function LoginPage() {
  const [username, setUsername] = useState(import.meta.env.VITE_DEMO_USERNAME?.trim() || '')
  const [password, setPassword] = useState(import.meta.env.VITE_DEMO_PASSWORD?.trim() || '')
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  async function submit(event: React.FormEvent) {
    event.preventDefault()
    setLoading(true)

    try {
      const response = await login({ username, password })
      localStorage.setItem('accessToken', response.accessToken)
      localStorage.setItem('refreshToken', response.refreshToken)
      localStorage.setItem('role', decodeRole(response.accessToken) || 'ANALYST')
      toast.success('Signed in successfully')
      navigate('/dashboard')
    } catch {
      toast.error('Unable to sign in. Verify your credentials.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-[radial-gradient(circle_at_top_left,_rgba(59,130,246,0.2),_transparent_28%),linear-gradient(135deg,_#0f172a_0%,_#111827_100%)] px-4 py-10 text-slate-100">
      <Card className="w-full max-w-md border-slate-800 bg-slate-950/80 p-0 shadow-2xl">
        <CardHeader className="border-b border-slate-800 px-6 py-5">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-white/10">
              <ShieldCheck size={20} />
            </div>
            <div>
              <CardTitle className="text-white">Secure sign in</CardTitle>
              <p className="text-sm text-slate-400">Enterprise pricing control center</p>
            </div>
          </div>
        </CardHeader>
        <CardContent className="px-6 py-6">
          <form onSubmit={submit} className="space-y-4">
            <div>
              <label className="mb-2 block text-sm text-slate-300">Username</label>
              <Input value={username} onChange={(e) => setUsername(e.target.value)} className="border-slate-800 bg-slate-900 text-white" />
            </div>
            <div>
              <label className="mb-2 block text-sm text-slate-300">Password</label>
              <Input type="password" value={password} onChange={(e) => setPassword(e.target.value)} className="border-slate-800 bg-slate-900 text-white" />
            </div>
            <Button type="submit" className="w-full" disabled={loading}>
              {loading ? 'Signing in…' : 'Access workspace'}
            </Button>
          </form>
          <div className="mt-6 rounded-2xl border border-slate-800 bg-slate-900/60 p-3 text-sm text-slate-400">
            <p className="flex items-center gap-2"><KeyRound size={14} /> Configure demo credentials with VITE_DEMO_USERNAME and VITE_DEMO_PASSWORD.</p>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
