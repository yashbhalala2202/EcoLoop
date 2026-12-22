import { lazy, Suspense, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Button from '../components/Button'
import Card from '../components/Card'
import Loader from '../components/Loader'
import { getWasteReport } from '../api/reports'

const ReportMap = lazy(() => import('../components/ReportLocationMap'))

function formatStatus(status) {
  return status.toLowerCase().replaceAll('_', ' ').replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function formatDate(value) {
  return new Date(value).toLocaleString(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
  })
}

function StatusTimeline({ events }) {
  return (
    <ol aria-label="Report status timeline" className="space-y-0">
      {events.map((event, index) => (
        <li className="relative flex gap-4 pb-6 last:pb-0" key={`${event.changedAt}-${index}`}>
          {index < events.length - 1 && (
            <span aria-hidden="true" className="absolute left-[0.45rem] top-3 h-full w-px bg-eco-200" />
          )}
          <span
            aria-hidden="true"
            className="relative mt-1 size-4 shrink-0 rounded-full border-4 border-eco-100 bg-eco-600"
          />
          <div className="min-w-0">
            <p className="font-semibold text-slate-900">{formatStatus(event.newStatus)}</p>
            <time className="text-sm text-slate-500" dateTime={event.changedAt}>
              {formatDate(event.changedAt)}
            </time>
            {event.reason && <p className="mt-1 text-sm text-slate-600">{event.reason}</p>}
          </div>
        </li>
      ))}
    </ol>
  )
}

function ReportDetailPage() {
  const { reportId } = useParams()
  const [loadedReport, setLoadedReport] = useState(null)
  const [requestFailure, setRequestFailure] = useState(null)
  const [retryKey, setRetryKey] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    getWasteReport(reportId, { signal: controller.signal })
      .then((report) => setLoadedReport({ reportId, report }))
      .catch((error) => {
        if (controller.signal.aborted) return
        const status = error.response?.status
        const message = status === 403
          ? 'You do not have permission to view this report.'
          : status === 404
            ? 'This report could not be found.'
            : error.response?.data?.message || 'The report could not be loaded.'
        setRequestFailure({ reportId, message })
      })

    return () => controller.abort()
  }, [reportId, retryKey])

  const report = loadedReport?.reportId === reportId ? loadedReport.report : null
  const failure = requestFailure?.reportId === reportId ? requestFailure.message : ''

  if (!report && !failure) {
    return (
      <Card>
        <Loader className="py-8" label="Loading report details" />
      </Card>
    )
  }

  if (failure) {
    return (
      <Card>
        <div className="py-5 text-center" role="alert">
          <p className="font-semibold text-red-700">{failure}</p>
          <div className="mt-4 flex flex-wrap justify-center gap-3">
            <Button
              onClick={() => {
                setRequestFailure(null)
                setRetryKey((key) => key + 1)
              }}
              variant="secondary"
            >
              Try again
            </Button>
            <Button as={Link} to="/citizen/reports">
              Back to my reports
            </Button>
          </div>
        </div>
      </Card>
    )
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <Link className="text-sm font-semibold text-eco-700 hover:text-eco-900" to="/citizen/reports">
            Back to my reports
          </Link>
          <h1 className="mt-3 text-3xl font-bold text-slate-900">Report #{report.id}</h1>
          <p className="mt-2 text-sm text-slate-600">
            Submitted {formatDate(report.createdAt)}
          </p>
        </div>
        <span className="w-fit rounded-full bg-eco-50 px-4 py-2 text-sm font-semibold text-eco-800">
          {formatStatus(report.status)}
        </span>
      </header>

      <div className="grid gap-6 lg:grid-cols-[minmax(0,1.4fr)_minmax(18rem,0.8fr)]">
        <div className="space-y-6">
          <Card title="Photos">
            {report.imageUrls.length > 0 ? (
              <div className="grid gap-3 sm:grid-cols-2">
                {report.imageUrls.map((imageUrl, index) => (
                  <img
                    alt={`Report ${report.id}, photo ${index + 1}`}
                    className="aspect-[4/3] w-full rounded-xl bg-slate-100 object-cover"
                    key={imageUrl}
                    loading="lazy"
                    src={imageUrl}
                  />
                ))}
              </div>
            ) : (
              <p className="text-sm text-slate-600">No report photos are available.</p>
            )}
          </Card>

          <Card title="Location">
            <p className="mb-4 text-sm text-slate-600">
              {report.address || 'Reported location'}
            </p>
            <Suspense fallback={<Loader className="py-8" label="Loading report map" />}>
              <ReportMap latitude={report.latitude} longitude={report.longitude} />
            </Suspense>
          </Card>
        </div>

        <div className="space-y-6">
          <Card title="Report details">
            <dl className="space-y-4 text-sm">
              <div>
                <dt className="font-semibold text-slate-700">Description</dt>
                <dd className="mt-1 whitespace-pre-wrap text-slate-600">
                  {report.description || 'No description provided.'}
                </dd>
              </div>
              <div>
                <dt className="font-semibold text-slate-700">Waste type</dt>
                <dd className="mt-1 text-slate-600">{formatStatus(report.wasteType)}</dd>
              </div>
              <div>
                <dt className="font-semibold text-slate-700">Severity</dt>
                <dd className="mt-1 text-slate-600">{formatStatus(report.severity)}</dd>
              </div>
            </dl>
          </Card>

          <Card title="Status history">
            {report.statusHistory.length > 0 ? (
              <StatusTimeline events={report.statusHistory} />
            ) : (
              <p className="text-sm text-slate-600">No status updates are available yet.</p>
            )}
          </Card>

          <Card title="Collector">
            {report.assignedCollector ? (
              <div className="flex items-center gap-3">
                {report.assignedCollector.avatarUrl ? (
                  <img
                    alt=""
                    className="size-12 rounded-full object-cover"
                    src={report.assignedCollector.avatarUrl}
                  />
                ) : (
                  <span aria-hidden="true" className="grid size-12 place-items-center rounded-full bg-eco-50 font-bold text-eco-700">
                    {report.assignedCollector.fullName.slice(0, 1).toUpperCase()}
                  </span>
                )}
                <p className="font-semibold text-slate-900">
                  {report.assignedCollector.fullName}
                </p>
              </div>
            ) : (
              <p className="text-sm text-slate-600">A collector has not been assigned yet.</p>
            )}
          </Card>
        </div>
      </div>
    </div>
  )
}

export default ReportDetailPage
