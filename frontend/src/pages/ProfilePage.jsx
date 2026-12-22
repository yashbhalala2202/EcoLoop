import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Card from '../components/Card'
import Button from '../components/Button'
import Input from '../components/Input'
import Loader from '../components/Loader'
import Toast from '../components/Toast'
import { getMyProfile, updateMyProfile } from '../api/profile'
import useAuth from '../hooks/useAuth'

const emptyProfile = {
  fullName: '',
  email: '',
  phone: '',
  address: '',
  city: '',
  avatarUrl: '',
}

function getErrorMessage(error) {
  if (error.response?.status === 401) {
    return 'Please sign in to load and update your profile.'
  }
  if (error.response?.status === 404) {
    return 'Your account profile was not found. Contact an administrator.'
  }
  return error.response?.data?.message ?? 'Could not load your profile. Please try again.'
}

function ProfilePage() {
  const { setUser } = useAuth()
  const [profile, setProfile] = useState(emptyProfile)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [loadError, setLoadError] = useState(false)
  const [retryCount, setRetryCount] = useState(0)
  const [errorMessage, setErrorMessage] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  useEffect(() => {
    let active = true

    getMyProfile()
      .then((data) => {
        if (!active) return
        const loadedProfile = {
          ...emptyProfile,
          ...data,
          phone: data.phone ?? '',
          address: data.address ?? '',
          city: data.city ?? '',
          avatarUrl: data.avatarUrl ?? '',
        }
        setProfile(loadedProfile)
        setUser((currentUser) => ({
          ...currentUser,
          ...loadedProfile,
        }))
      })
      .catch((error) => {
        if (active) {
          setLoadError(true)
          setErrorMessage(getErrorMessage(error))
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [retryCount, setUser])

  function handleChange(event) {
    const { name, value } = event.target
    setProfile((current) => ({ ...current, [name]: value }))
    setErrorMessage('')
    setSuccessMessage('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    setErrorMessage('')
    setSuccessMessage('')

    try {
      const updatedProfile = await updateMyProfile({
        fullName: profile.fullName,
        phone: profile.phone,
        address: profile.address,
        city: profile.city,
        avatarUrl: profile.avatarUrl,
      })
      const nextProfile = {
        ...emptyProfile,
        ...updatedProfile,
        phone: updatedProfile.phone ?? '',
        address: updatedProfile.address ?? '',
        city: updatedProfile.city ?? '',
        avatarUrl: updatedProfile.avatarUrl ?? '',
      }
      setProfile(nextProfile)
      setUser((currentUser) => ({
        ...currentUser,
        ...nextProfile,
      }))
      setSuccessMessage('Profile saved. Your account menu is up to date.')
    } catch (error) {
      setErrorMessage(getErrorMessage(error))
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <Loader className="mt-8" label="Loading your profile" />
  }

  if (loadError) {
    return (
      <>
        <h1>My profile</h1>
        <Toast className="mt-6" type="error">
          {errorMessage}
        </Toast>
        <Button
          className="mt-4"
          onClick={() => {
            setLoading(true)
            setLoadError(false)
            setErrorMessage('')
            setRetryCount((current) => current + 1)
          }}
          type="button"
        >
          Try again
        </Button>
      </>
    )
  }

  return (
    <>
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1>My profile</h1>
          <p className="muted-copy">
            Keep your contact details and profile image up to date.
          </p>
        </div>
        <Button as={Link} to="/change-password" variant="secondary">
          Change password
        </Button>
      </div>
      {errorMessage && (
        <Toast className="mt-6" type="error">
          {errorMessage}
        </Toast>
      )}
      {successMessage && (
        <Toast className="mt-6" type="success">
          {successMessage}
        </Toast>
      )}

      <Card className="dashboard-card max-w-2xl">
        <form className="grid gap-5" onSubmit={handleSubmit}>
          <div className="flex items-center gap-4">
            {profile.avatarUrl ? (
              <img
                alt={`${profile.fullName}'s avatar`}
                className="size-16 rounded-full border border-slate-200 object-cover"
                src={profile.avatarUrl}
              />
            ) : (
              <div
                aria-label="Profile image placeholder"
                className="grid size-16 place-items-center rounded-full bg-eco-100 text-xl font-bold text-eco-700"
              >
                {profile.fullName.charAt(0).toUpperCase()}
              </div>
            )}
            <p className="text-sm text-slate-600">
              Add an image URL to preview your profile photo.
            </p>
          </div>

          <Input
            autoComplete="name"
            label="Full name"
            maxLength={120}
            name="fullName"
            onChange={handleChange}
            required
            value={profile.fullName}
          />
          <Input
            autoComplete="email"
            label="Email"
            readOnly
            value={profile.email}
          />
          <Input
            autoComplete="tel"
            label="Phone"
            maxLength={16}
            name="phone"
            onChange={handleChange}
            pattern="(\+?[1-9][0-9]{7,14})?"
            placeholder="+919876543210"
            value={profile.phone}
          />
          <Input
            autoComplete="street-address"
            label="Address"
            maxLength={500}
            name="address"
            onChange={handleChange}
            value={profile.address}
          />
          <Input
            autoComplete="address-level2"
            label="City"
            maxLength={100}
            name="city"
            onChange={handleChange}
            value={profile.city}
          />
          <Input
            label="Avatar image URL"
            maxLength={2048}
            name="avatarUrl"
            onChange={handleChange}
            pattern="https?://.+"
            placeholder="https://example.com/avatar.jpg"
            type="url"
            value={profile.avatarUrl}
          />
          <div>
            <Button disabled={saving} type="submit">
              {saving ? 'Saving…' : 'Save profile'}
            </Button>
          </div>
        </form>
      </Card>
    </>
  )
}

export default ProfilePage
