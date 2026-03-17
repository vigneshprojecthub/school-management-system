import { useQuery } from '@tanstack/react-query'
import { transportApi } from '../services/api'
import { StatCard, PageLoader, Empty } from '../components/ui'
import { Truck, MapPin, Users } from 'lucide-react'

export default function TransportPage() {
  const { data: routes, isLoading: loadingRoutes } = useQuery({
    queryKey: ['transport-routes'],
    queryFn:  () => transportApi.routes().then(r => r.data.data),
  })
  const { data: buses, isLoading: loadingBuses } = useQuery({
    queryKey: ['transport-buses'],
    queryFn:  () => transportApi.buses().then(r => r.data.data),
  })

  const routeList = Array.isArray(routes) ? routes : []
  const busList   = Array.isArray(buses)  ? buses  : []

  return (
    <div className="space-y-6 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Transport</h2>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <StatCard label="Total Routes" value={routeList.length} icon={MapPin}  color="blue" />
        <StatCard label="Active Buses"  value={busList.length}  icon={Truck}   color="green" />
        <StatCard label="Students"      value="—"               icon={Users}   color="amber" />
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        {/* Routes */}
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 mb-4">Routes</h3>
          {loadingRoutes ? <PageLoader /> : !routeList.length
            ? <Empty message="No routes configured" />
            : <div className="space-y-3">
                {routeList.map(r => (
                  <div key={r.id} className="p-4 bg-slate-50 rounded-xl">
                    <div className="flex items-center justify-between mb-1">
                      <span className="font-medium text-slate-800 text-sm">{r.routeName}</span>
                      <span className="badge-blue text-xs">{r.routeNumber}</span>
                    </div>
                    <div className="text-xs text-slate-500 flex items-center gap-1">
                      <MapPin className="w-3 h-3" />
                      {r.startPoint} → {r.endPoint}
                      {r.distanceKm && <span className="ml-2">· {r.distanceKm} km</span>}
                    </div>
                  </div>
                ))}
              </div>
          }
        </div>

        {/* Buses */}
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 mb-4">Buses</h3>
          {loadingBuses ? <PageLoader /> : !busList.length
            ? <Empty message="No buses registered" />
            : <div className="space-y-3">
                {busList.map(b => (
                  <div key={b.id} className="p-4 bg-slate-50 rounded-xl">
                    <div className="flex items-center justify-between mb-1">
                      <div className="flex items-center gap-2">
                        <Truck className="w-4 h-4 text-slate-400" />
                        <span className="font-medium text-slate-800 text-sm font-mono">{b.registrationNumber}</span>
                      </div>
                      <span className={b.isActive ? 'badge-green' : 'badge-red'}>
                        {b.isActive ? 'Active' : 'Inactive'}
                      </span>
                    </div>
                    <div className="text-xs text-slate-500">
                      Capacity: {b.capacity} seats
                      {b.driver?.fullName && ` · Driver: ${b.driver.fullName}`}
                    </div>
                  </div>
                ))}
              </div>
          }
        </div>
      </div>
    </div>
  )
}
