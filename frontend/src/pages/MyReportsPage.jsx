import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Button from '../components/Button'
import Card from '../components/Card'
import Loader from '../components/Loader'
import { getMyReports } from '../api/reports'

const statuses = [
  'ALL',
  'SUBMITTED',
  'AI_PROCESSED',
  'OPEN',
  'ASSIGNED',
  'IN_PROGRESS',
  'COMPLETED',
  'VERIFIED',
  'CLOSED',
  'DUPLICATE',
  'REJECTED',
  'DISPUTED',
  'CANCELLED',
]
const pageSize = 12

function formatStatus(status) {
  return status.toLowerCase().replaceAll('_', ' ').replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function formatDate(value) {
  return new Date(value).toLocaleString(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
  })
}

function MyReportsPage() {
  const [selectedStatus, setSelectedStatus] = useState('ALL')
  const [page, setPage] = useState(0)
  const [reloadKey, setReloadKey] = useState(0)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    getMyReports({
      status: selectedStatus === 'ALL' ? undefined : selectedStatus,
      page,
      size: pageSize,
      signal: controller.signal,
    })
      .then(setResult)
      .catch((requestError) => {
        if (!controller.signal.aborted) {
          setError(requestError.response?.data?.message || 'Your reports could not be loaded.')
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })

    return () => controller.abort()
  }, [selectedStatus, page, reloadKey])

  function chooseStatus(status) {
    if (status === selectedStatus && page === 0) return
    setSelectedStatus(status)
    setPage(0)
    setError('')
    setLoading(true)
  }

  function changePage(nextPage) {
    setPage(nextPage)
    setError('')
    setLoading(true)
  }

  const reports = result?.content ?? []

  return (
    <div className="space-y-6">
      <header className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">My reports</h1>
          <p className="mt-2 text-sm text-slate-600">
            Follow the status and history of the waste you have reported.
          </p>
        </div>
        <Button as={Link} to="/citizen/reports/new">
          Report waste
        </Button>
      </header>

      <nav aria-label="Filter reports by status" className="flex gap-2 overflow-x-auto pb-2">
        {statuses.map((status) => {
          const active = selectedStatus === status
          return (
            <button
              aria-pressed={active}
              className={`shrink-0 rounded-full border px-4 py-2 text-sm font-semibold transition ${
                active
                  ? 'border-eco-700 bg-eco-700 text-white'
                  : 'border-slate-200 bg-white text-slate-700 hover:border-eco-500 hover:text-eco-700'
              }`}
              key={status}
              onClick={() => chooseStatus(status)}
              type="button"
            >
              {status === 'ALL' ? 'All statuses' : formatStatus(status)}
            </button>
          )
        })}
      </nav>

      {loading ? (
        <Card>
          <Loader className="py-8" label="Loading your reports" />
        </Card>
      ) : error ? (
        <Card>
          <div className="py-5 text-center" role="alert">
            <p className="font-semibold text-red-700">{error}</p>
            <Button
              className="mt-4"
              onClick={() => {
                setLoading(true)
                setError('')
                setReloadKey((key) => key + 1)
              }}
              variant="secondary"
            >
              Try again
            </Button>
          </div>
        </Card>
      ) : reports.length === 0 ? (
        <Card>
          <div className="py-8 text-center">
            <h2 className="text-lg font-semibold text-slate-900">
              {selectedStatus === 'ALL' ? 'No reports yet' : `No ${formatStatus(selectedStatus).toLowerCase()} reports`}
            </h2>
            <p className="mt-2 text-sm text-slate-600">
              {selectedStatus === 'ALL'
                ? 'Your submitted waste reports will appear here.'
                : 'Try another status filter to find a report.'}
            </p>
            {selectedStatus === 'ALL' && (
              <Button as={Link} className="mt-4" to="/citizen/reports/new">
                Create your first report
              </Button>
            )}
          </div>
        </Card>
      ) : (
        <>
          <div aria-live="polite" className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {reports.map((report) => (
              <Card className="overflow-hidden p-0" key={report.id}>
                {report.imageUrls.length > 0 ? (
                  <div
                    aria-label={`${report.imageUrls.length} report photos`}
                    className="flex h-36 gap-1 overflow-hidden bg-slate-100"
                  >
                    {report.imageUrls.slice(0, 3).map((imageUrl, index) => (
                      <img
                        alt={`Waste report ${report.id}, photo ${index + 1}`}
                        className="min-w-0 flex-1 object-cover"
                        key={imageUrl}
                        loading="lazy"
                        src={imageUrl}
                      />
                    ))}
                  </div>
                ) : (
                  <div className="flex h-36 items-center justify-center bg-slate-100 text-sm text-slate-500">
                    No photos
                  </div>
                )}
                <div className="space-y-3 p-5">
                  <div className="flex items-start justify-between gap-3">
                    <h2 className="font-bold text-slate-900">Report #{report.id}</h2>
                    <span className="rounded-full bg-eco-50 px-3 py-1 text-xs font-semibold text-eco-800">
                      {formatStatus(report.status)}
                    </span>
                  </div>
                  <p className="text-sm text-slate-600">
                    {report.address || report.description || 'Location details not available'}
                  </p>
                  <time className="block text-xs text-slate-500" dateTime={report.createdAt}>
                    Submitted {formatDate(report.createdAt)}
                  </time>
                  <Button
                    as={Link}
                    className="w-full"
                    to={`/citizen/reports/${report.id}`}
                    variant="secondary"
                  >
                    View report details
                  </Button>
                </div>
              </Card>
            ))}
          </div>

          <div className="flex flex-col items-center justify-between gap-3 sm:flex-row">
            <p className="text-sm text-slate-600">
              {result.totalElements} {result.totalElements === 1 ? 'report' : 'reports'}
              {result.totalPages > 0 && ` · Page ${result.page + 1} of ${result.totalPages}`}
            </p>
            <div className="flex gap-2">
              <Button
                disabled={result.page === 0}
                onClick={() => changePage(result.page - 1)}
                variant="secondary"
              >
                Previous
              </Button>
              <Button
                disabled={result.page + 1 >= result.totalPages}
                onClick={() => changePage(result.page + 1)}
                variant="secondary"
              >
                Next
              </Button>
            </div>
          </div>
        </>
      )}
    </div>
  )
}

export default MyReportsPage
