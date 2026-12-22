import { useEffect } from 'react'
import { MapContainer, Marker, TileLayer, useMap, useMapEvents } from 'react-leaflet'

const defaultCenter = [23.0225, 72.5714]

function MapCenter({ position }) {
  const map = useMap()

  useEffect(() => {
    if (position) map.setView(position, Math.max(map.getZoom(), 16))
  }, [map, position])

  return null
}

function MapClickHandler({ onSelect }) {
  useMapEvents({
    click(event) {
      onSelect(event.latlng)
    },
  })

  return null
}

function LocationPicker({ latitude, longitude, onChange }) {
  const position = latitude == null || longitude == null
    ? null
    : [latitude, longitude]

  function selectLocation(point) {
    onChange({
      latitude: Number(point.lat.toFixed(7)),
      longitude: Number(point.lng.toFixed(7)),
    })
  }

  return (
    <div className="overflow-hidden rounded-2xl border border-slate-300">
      <MapContainer
        center={position ?? defaultCenter}
        className="relative z-0 h-72 w-full sm:h-96"
        scrollWheelZoom
        zoom={position ? 16 : 12}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <MapCenter position={position} />
        <MapClickHandler onSelect={selectLocation} />
        {position && (
          <Marker
            draggable
            eventHandlers={{
              dragend(event) {
                selectLocation(event.target.getLatLng())
              },
            }}
            position={position}
          />
        )}
      </MapContainer>
    </div>
  )
}

export default LocationPicker
