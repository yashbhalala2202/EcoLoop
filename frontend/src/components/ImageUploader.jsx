import { useEffect, useRef, useState } from 'react'
import { deleteImage, uploadImage } from '../api/images'

const allowedTypes = new Set(['image/jpeg', 'image/png', 'image/webp'])
const maxFileSize = 5 * 1024 * 1024

function getErrorMessage(error) {
  return error.response?.data?.message ?? 'Image upload failed. Please try again.'
}

function ImageUploader({
  capture,
  label = 'Images',
  maxFiles = Number.POSITIVE_INFINITY,
  onChange = () => {},
  value = [],
}) {
  const [selectedFiles, setSelectedFiles] = useState([])
  const [uploading, setUploading] = useState(false)
  const [deletingId, setDeletingId] = useState('')
  const [errorMessage, setErrorMessage] = useState('')
  const previewUrls = useRef(new Set())

  useEffect(
    () => () => {
      previewUrls.current.forEach((url) => URL.revokeObjectURL(url))
      previewUrls.current.clear()
    },
    [],
  )

  function releasePreview(url) {
    URL.revokeObjectURL(url)
    previewUrls.current.delete(url)
  }

  function handleFileSelection(event) {
    const files = Array.from(event.target.files ?? [])
    const availableSlots = Math.max(0, maxFiles - value.length - selectedFiles.length)
    const invalidFiles = files.filter(
      (file) => !allowedTypes.has(file.type) || file.size > maxFileSize,
    )
    const validFiles = files.filter(
      (file) => allowedTypes.has(file.type) && file.size <= maxFileSize,
    )
    const acceptedFiles = validFiles.slice(0, availableSlots)

    if (invalidFiles.length > 0) {
      const invalidFile = invalidFiles[0]
      setErrorMessage(
        !allowedTypes.has(invalidFile.type)
          ? 'Choose JPG, PNG, or WebP images only.'
          : 'Each image must be 5 MB or smaller.',
      )
    } else if (validFiles.length > availableSlots) {
      setErrorMessage(`You can upload up to ${maxFiles} image(s).`)
    } else {
      setErrorMessage('')
    }

    if (acceptedFiles.length > 0) {
      const queuedFiles = acceptedFiles.map((file) => {
        const previewUrl = URL.createObjectURL(file)
        previewUrls.current.add(previewUrl)
        return {
          id: `${Date.now()}-${Math.random().toString(36).slice(2)}`,
          file,
          previewUrl,
          progress: 0,
          status: 'queued',
        }
      })
      setSelectedFiles((current) => [...current, ...queuedFiles])
    }

    event.target.value = ''
  }

  function removeSelectedFile(fileId) {
    const selected = selectedFiles.find((file) => file.id === fileId)
    if (selected) releasePreview(selected.previewUrl)
    setSelectedFiles((current) => current.filter((file) => file.id !== fileId))
  }

  async function handleUpload() {
    if (selectedFiles.length === 0 || uploading) return

    setUploading(true)
    setErrorMessage('')
    let updatedValue = [...value]

    for (const selected of selectedFiles) {
      setSelectedFiles((current) =>
        current.map((file) =>
          file.id === selected.id ? { ...file, status: 'uploading' } : file,
        ),
      )

      try {
        const uploaded = await uploadImage(selected.file, {
          onUploadProgress: (progressEvent) => {
            if (!progressEvent.total) return
            const progress = Math.round(
              (progressEvent.loaded / progressEvent.total) * 100,
            )
            setSelectedFiles((current) =>
              current.map((file) =>
                file.id === selected.id ? { ...file, progress } : file,
              ),
            )
          },
        })
        updatedValue = [...updatedValue, uploaded]
        onChange(updatedValue)
        releasePreview(selected.previewUrl)
        setSelectedFiles((current) =>
          current.filter((file) => file.id !== selected.id),
        )
      } catch (error) {
        setSelectedFiles((current) =>
          current.map((file) =>
            file.id === selected.id
              ? { ...file, status: 'error', error: getErrorMessage(error) }
              : file,
          ),
        )
      }
    }

    setUploading(false)
  }

  async function handleRemoveUploaded(image) {
    setDeletingId(image.publicId)
    setErrorMessage('')

    try {
      await deleteImage(image.publicId)
      onChange(value.filter((current) => current.publicId !== image.publicId))
    } catch (error) {
      setErrorMessage(getErrorMessage(error))
    } finally {
      setDeletingId('')
    }
  }

  return (
    <section aria-label={label} className="grid gap-3">
      <div className="flex flex-wrap items-center gap-3">
        <label className="inline-flex min-h-11 cursor-pointer items-center justify-center rounded-xl bg-eco-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-eco-700">
          Choose images
          <input
            accept="image/jpeg,image/png,image/webp"
            capture={capture}
            className="sr-only"
            disabled={uploading || value.length + selectedFiles.length >= maxFiles}
            multiple
            onChange={handleFileSelection}
            type="file"
          />
        </label>
        {selectedFiles.length > 0 && (
          <button
            className="min-h-11 rounded-xl border border-eco-600 px-5 py-2.5 text-sm font-semibold text-eco-700 hover:bg-eco-50 disabled:cursor-not-allowed disabled:opacity-50"
            disabled={uploading}
            onClick={handleUpload}
            type="button"
          >
            {uploading ? 'Uploading…' : `Upload ${selectedFiles.length} image(s)`}
          </button>
        )}
      </div>

      {errorMessage && (
        <p className="text-sm text-red-700" role="alert">
          {errorMessage}
        </p>
      )}

      {value.length === 0 && selectedFiles.length === 0 ? (
        <p className="rounded-xl border border-dashed border-slate-300 p-4 text-sm text-slate-500">
          No images uploaded yet.
        </p>
      ) : (
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {value.map((image) => (
            <div
              className="overflow-hidden rounded-xl border border-slate-200"
              key={image.publicId}
            >
              <img
                alt="Uploaded image preview"
                className="aspect-square w-full object-cover"
                src={image.secureUrl}
              />
              <button
                className="min-h-10 w-full px-3 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50"
                disabled={uploading || deletingId === image.publicId}
                onClick={() => handleRemoveUploaded(image)}
                type="button"
              >
                {deletingId === image.publicId ? 'Removing…' : 'Remove image'}
              </button>
            </div>
          ))}
          {selectedFiles.map((file) => (
            <div
              className="overflow-hidden rounded-xl border border-slate-200"
              key={file.id}
            >
              <img
                alt={`Preview of ${file.file.name}`}
                className="aspect-square w-full object-cover"
                src={file.previewUrl}
              />
              <div className="grid gap-1 p-2">
                <p className="truncate text-xs text-slate-600">{file.file.name}</p>
                {file.status === 'uploading' ? (
                  <progress
                    aria-label={`Uploading ${file.file.name}`}
                    className="w-full accent-eco-600"
                    max="100"
                    value={file.progress}
                  />
                ) : (
                  <span className="text-xs text-slate-500">
                    {file.status === 'error' ? file.error : 'Ready to upload'}
                  </span>
                )}
                {file.status !== 'uploading' && (
                  <button
                    className="min-h-9 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50"
                    disabled={uploading}
                    onClick={() => removeSelectedFile(file.id)}
                    type="button"
                  >
                    Remove
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  )
}

export default ImageUploader
