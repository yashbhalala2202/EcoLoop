import { lazy, Suspense, useState } from 'react'
import { Link } from 'react-router-dom'
import Button from '../components/Button'
import Card from '../components/Card'
import ImageUploader from '../components/ImageUploader'
import { createWasteReport, reverseGeocode, searchLocations } from '../api/reports'

const steps = ['Photos', 'Location', 'Details', 'Review']
const LocationPicker = lazy(() => import('../components/LocationPicker'))

function CreateReportPage() {
  const [step, setStep] = useState(0)
  const [images, setImages] = useState([])
  const [latitude, setLatitude] = useState(null)
  const [longitude, setLongitude] = useState(null)
  const [accuracy, setAccuracy] = useState(null)
  const [address, setAddress] = useState('')
  const [locationQuery, setLocationQuery] = useState('')
  const [searchResults, setSearchResults] = useState([])
  const [description, setDescription] = useState('')
  const [busy, setBusy] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [success, setSuccess] = useState(null)

  function startAnotherReport() {
    setSuccess(null)
    setStep(0)
    setImages([])
    setLatitude(null)
    setLongitude(null)
    setAccuracy(null)
    setAddress('')
    setDescription('')
  }

  function updateLocation(location) {
    setLatitude(location.latitude)
    setLongitude(location.longitude)
    setAccuracy(location.accuracy ?? null)
    setErrorMessage('')
  }

  async function findLocations(event) {
    event.preventDefault()
    const query = locationQuery.trim()
    if (query.length < 2 || busy) return

    setBusy(true)
    setErrorMessage('')
    setSearchResults([])
    try {
      const results = await searchLocations(query)
      setSearchResults(results)
      if (results.length === 0) {
        setErrorMessage('No locations matched that search. Try a nearby area or landmark.')
      } else {
        selectSearchResult(results[0])
      }
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message
          ?? 'Location search failed. You can still choose a point directly on the map.',
      )
    } finally {
      setBusy(false)
    }
  }

  function selectSearchResult(result) {
    updateLocation({
      latitude: Number(result.latitude),
      longitude: Number(result.longitude),
    })
    setAddress(result.displayName)
  }

  function useCurrentLocation() {
    setErrorMessage('')
    if (!navigator.geolocation) {
      setErrorMessage('Location services are not supported by this browser.')
      return
    }

    setBusy(true)
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        updateLocation({
          latitude: coords.latitude,
          longitude: coords.longitude,
          accuracy: coords.accuracy,
        })
        setBusy(false)
      },
      (error) => {
        setErrorMessage(
          error.code === error.PERMISSION_DENIED
            ? 'Allow location access in your browser, or choose the location on the map.'
            : 'Could not determine your location. Choose it on the map instead.',
        )
        setBusy(false)
      },
      { enableHighAccuracy: true, timeout: 15000, maximumAge: 0 },
    )
  }

  async function findAddress() {
    if (latitude == null || longitude == null || busy) return

    setBusy(true)
    setErrorMessage('')
    try {
      const result = await reverseGeocode(latitude, longitude)
      setAddress(result.address)
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message
          ?? 'Address lookup failed. You can enter the address manually.',
      )
    } finally {
      setBusy(false)
    }
  }

  function nextStep() {
    setErrorMessage('')
    if (step === 0 && images.length === 0) {
      setErrorMessage('Upload at least one photo before continuing.')
      return
    }
    if (step === 1 && (latitude == null || longitude == null)) {
      setErrorMessage('Choose the waste location on the map or use your current location.')
      return
    }
    setStep((current) => Math.min(current + 1, steps.length - 1))
  }

  async function submitReport() {
    if (busy) return
    setBusy(true)
    setErrorMessage('')
    try {
      const report = await createWasteReport({
        images: images.map(({ secureUrl, publicId }) => ({ secureUrl, publicId })),
        latitude,
        longitude,
        address: address.trim() || null,
        description: description.trim() || null,
      })
      setSuccess(report)
    } catch (error) {
      setErrorMessage(
        error.response?.data?.message
          ?? 'Your report could not be submitted. Please try again.',
      )
    } finally {
      setBusy(false)
    }
  }

  if (success) {
    return (
      <section className="mx-auto grid w-full max-w-2xl gap-5">
        <p className="eyebrow">Report submitted</p>
        <Card title="Thank you for helping your community">
          <p className="text-slate-700">
            Your report <strong>#{success.id}</strong> was submitted with status{' '}
            <strong>{success.status}</strong>.
          </p>
          <p className="mt-2 text-sm text-slate-600">
            Open your report to review its photos, location, and status history.
          </p>
          <div className="mt-5 flex flex-wrap gap-3">
            <Button as={Link} to={`/citizen/reports/${success.id}`}>
              View report
            </Button>
            <Button as={Link} to="/citizen/reports">
              Back to my reports
            </Button>
            <Button onClick={startAnotherReport} variant="secondary">
              Submit another report
            </Button>
          </div>
        </Card>
      </section>
    )
  }

  return (
    <section className="mx-auto grid w-full max-w-3xl gap-5">
      <div>
        <p className="eyebrow">Citizen workspace</p>
        <h1 className="mt-2">Report waste</h1>
        <p className="muted-copy mt-2">
          Add photos, mark the location, and review the details before submitting.
        </p>
      </div>

      <ol aria-label="Report steps" className="grid grid-cols-4 gap-2">
        {steps.map((label, index) => (
          <li
            aria-current={index === step ? 'step' : undefined}
            className={`rounded-xl px-2 py-3 text-center text-xs font-semibold sm:text-sm ${
              index === step ? 'bg-eco-600 text-white' : 'bg-eco-50 text-eco-700'
            }`}
            key={label}
          >
            <span className="hidden sm:inline">{index + 1}. </span>{label}
          </li>
        ))}
      </ol>

      {errorMessage && (
        <p className="rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-800" role="alert">
          {errorMessage}
        </p>
      )}

      {step === 0 && (
        <Card title="1. Add photos">
          <p className="mb-4 text-sm text-slate-600">
            Upload 1–5 JPG, PNG, or WebP photos. Each file can be up to 5 MB.
            On mobile, choose the camera option to take a photo.
          </p>
          <ImageUploader
            capture="environment"
            label="Waste report photos"
            maxFiles={5}
            onChange={setImages}
            value={images}
          />
        </Card>
      )}

      {step === 1 && (
        <Card title="2. Mark the location">
          <p className="mb-4 text-sm text-slate-600">
            Search for an area, use GPS, or tap the map and drag the marker to the waste location.
          </p>
          <form className="mb-4 flex flex-wrap gap-2" onSubmit={findLocations}>
            <label className="sr-only" htmlFor="location-search">Search for an area or landmark</label>
            <input
              autoComplete="off"
              className="min-h-11 min-w-0 flex-1 rounded-xl border border-slate-300 bg-white px-3.5 text-slate-900 outline-none focus:border-eco-600 focus:ring-2 focus:ring-eco-100"
              id="location-search"
              maxLength={200}
              minLength={2}
              onChange={(event) => setLocationQuery(event.target.value)}
              placeholder="Search area, street, or landmark"
              value={locationQuery}
            />
            <Button disabled={busy || locationQuery.trim().length < 2} type="submit" variant="secondary">
              {busy ? 'Searching…' : 'Search map'}
            </Button>
          </form>
          {searchResults.length > 0 && (
            <div className="mb-4">
              <p className="mb-2 text-sm text-slate-600" role="status">
                Map moved to the first result. Select another result to move the pin.
              </p>
              <ul aria-label="Location search results" className="grid gap-2">
                {searchResults.map((result, index) => (
                  <li key={`${result.displayName}-${index}`}>
                    <button
                      className="min-h-11 w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-left text-sm text-slate-700 hover:border-eco-500 hover:bg-eco-50 focus:outline-none focus:ring-2 focus:ring-eco-600"
                      onClick={() => selectSearchResult(result)}
                      type="button"
                    >
                      {result.displayName}
                    </button>
                  </li>
                ))}
              </ul>
            </div>
          )}
          <div className="mb-4 flex flex-wrap items-center gap-3">
            <Button disabled={busy} onClick={useCurrentLocation} type="button">
              {busy ? 'Finding location…' : 'Use my current location'}
            </Button>
            {latitude != null && (
              <p className="text-sm text-slate-600" role="status">
                {accuracy == null
                  ? 'Map pin selected; GPS accuracy is unavailable.'
                  : `GPS accuracy: about ${Math.max(1, Math.round(accuracy))} m`}
              </p>
            )}
          </div>
          <Suspense
            fallback={
              <div className="grid h-72 place-items-center rounded-2xl border border-slate-300 bg-white text-sm text-slate-600 sm:h-96">
                Loading map…
              </div>
            }
          >
            <LocationPicker
              latitude={latitude}
              longitude={longitude}
              onChange={updateLocation}
            />
          </Suspense>
          {latitude != null && (
            <p className="mt-3 break-all text-xs text-slate-500">
              {latitude.toFixed(6)}, {longitude.toFixed(6)}
            </p>
          )}
        </Card>
      )}

      {step === 2 && (
        <Card title="3. Add details">
          <div className="grid gap-5">
            <div className="grid gap-2">
              <label className="text-sm font-semibold text-slate-700" htmlFor="report-address">
                Address
              </label>
              <div className="flex flex-wrap gap-2">
                <input
                  className="min-h-11 min-w-0 flex-1 rounded-xl border border-slate-300 bg-white px-3.5 text-slate-900 outline-none focus:border-eco-600 focus:ring-2 focus:ring-eco-100"
                  id="report-address"
                  maxLength={500}
                  onChange={(event) => setAddress(event.target.value)}
                  placeholder="Street, area, or nearby landmark"
                  value={address}
                />
                <Button disabled={busy} onClick={findAddress} type="button" variant="secondary">
                  {busy ? 'Looking up…' : 'Find address'}
                </Button>
              </div>
            </div>
            <div className="grid gap-1.5">
              <label className="text-sm font-semibold text-slate-700" htmlFor="report-description">
                Description (optional)
              </label>
              <textarea
                className="min-h-32 rounded-xl border border-slate-300 bg-white px-3.5 py-3 text-slate-900 outline-none focus:border-eco-600 focus:ring-2 focus:ring-eco-100"
                id="report-description"
                maxLength={2000}
                onChange={(event) => setDescription(event.target.value)}
                placeholder="Describe the waste and any nearby landmarks."
                value={description}
              />
              <span className="text-right text-xs text-slate-500">{description.length}/2000</span>
            </div>
          </div>
        </Card>
      )}

      {step === 3 && (
        <Card title="4. Review your report">
          <div className="grid gap-4">
            <div>
              <h2 className="font-semibold text-slate-800">Photos ({images.length})</h2>
              <div className="mt-2 grid grid-cols-2 gap-3 sm:grid-cols-3">
                {images.map((image) => (
                  <img
                    alt="Waste report"
                    className="aspect-square w-full rounded-xl object-cover"
                    key={image.publicId}
                    src={image.secureUrl}
                  />
                ))}
              </div>
            </div>
            <div>
              <h2 className="font-semibold text-slate-800">Location</h2>
              <p className="mt-1 text-sm text-slate-600">
                {latitude?.toFixed(6)}, {longitude?.toFixed(6)}
                {accuracy == null
                  ? ' · Pin selected manually; GPS accuracy unavailable'
                  : ` · GPS accuracy about ${Math.max(1, Math.round(accuracy))} m`}
              </p>
              {address && <p className="mt-1 text-sm text-slate-600">{address}</p>}
            </div>
            <div>
              <h2 className="font-semibold text-slate-800">Description</h2>
              <p className="mt-1 whitespace-pre-wrap text-sm text-slate-600">
                {description || 'No description added.'}
              </p>
            </div>
          </div>
        </Card>
      )}

      <div className="flex flex-wrap justify-between gap-3">
        <Button
          disabled={step === 0 || busy}
          onClick={() => {
            setErrorMessage('')
            setStep((current) => Math.max(current - 1, 0))
          }}
          type="button"
          variant="secondary"
        >
          Back
        </Button>
        {step < steps.length - 1 ? (
          <Button disabled={busy} onClick={nextStep} type="button">
            Continue
          </Button>
        ) : (
          <Button disabled={busy} onClick={submitReport} type="button">
            {busy ? 'Submitting…' : 'Submit report'}
          </Button>
        )}
      </div>
    </section>
  )
}

export default CreateReportPage
