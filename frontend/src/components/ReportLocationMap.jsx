import { MapContainer, Marker, TileLayer } from 'react-leaflet'

function ReportLocationMap({ latitude, longitude }) {
  const position = [Number(latitude), Number(longitude)]

  return (
    <div className="overflow-hidden rounded-xl border border-slate-200">
      <MapContainer
        center={position}
        className="relative z-0 h-64 w-full"
        scrollWheelZoom={false}
        zoom={15}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <Marker position={position} />
      </MapContainer>
    </div>
  )
}

export default ReportLocationMap
