import { useEffect, useMemo, useRef, useState } from 'react';
import * as maplibregl from 'maplibre-gl';
import { Crosshair, Layers, LocateFixed, Phone, MessageCircle, Navigation } from 'lucide-react';
import type { DonorDto, TrackingSessionDto } from '../../types';
import { Button } from '../ui';

type MapStyleMode = 'esri-satellite' | 'esri-hybrid' | 'carto-voyager';

const ESRI_IMAGERY_TILES =
  'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}';
const ESRI_BOUNDARIES_TILES =
  'https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}';
const ESRI_TRANSPORT_TILES =
  'https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Transportation/MapServer/tile/{z}/{y}/{x}';
const CARTO_VOYAGER_STYLE =
  'https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json';

function buildStyle(mode: MapStyleMode): maplibregl.StyleSpecification | string {
  if (mode === 'carto-voyager') return CARTO_VOYAGER_STYLE;

  const sources: maplibregl.StyleSpecification['sources'] = {
    'esri-satellite': {
      type: 'raster',
      tiles: [ESRI_IMAGERY_TILES],
      tileSize: 256,
      attribution: 'Sources: Esri, Maxar, Earthstar Geographics',
    },
  };
  const layers: maplibregl.LayerSpecification[] = [
    { id: 'esri-imagery', type: 'raster', source: 'esri-satellite' },
  ];

  if (mode === 'esri-hybrid') {
    sources['esri-transport'] = {
      type: 'raster',
      tiles: [ESRI_TRANSPORT_TILES],
      tileSize: 256,
    };
    sources['esri-places'] = {
      type: 'raster',
      tiles: [ESRI_BOUNDARIES_TILES],
      tileSize: 256,
    };
    layers.push(
      { id: 'esri-transport-layer', type: 'raster', source: 'esri-transport' },
      { id: 'esri-places-layer', type: 'raster', source: 'esri-places' }
    );
  }

  return { version: 8, sources, layers };
}

function createCircleGeoJson(lat: number, lng: number, radiusKm: number) {
  const points = 64;
  const coords: [number, number][] = [];
  const distanceX = radiusKm / (111.32 * Math.cos((lat * Math.PI) / 180));
  const distanceY = radiusKm / 110.574;
  for (let i = 0; i <= points; i++) {
    const theta = (i / points) * (2 * Math.PI);
    coords.push([lng + distanceX * Math.cos(theta), lat + distanceY * Math.sin(theta)]);
  }
  return {
    type: 'FeatureCollection' as const,
    features: [
      {
        type: 'Feature' as const,
        properties: {},
        geometry: { type: 'Polygon' as const, coordinates: [coords] },
      },
    ],
  };
}

interface MapLibreDonorMapProps {
  donors: DonorDto[];
  recipientLat: number | null;
  recipientLng: number | null;
  radiusKm: number;
  selectedDonor: DonorDto | null;
  onSelectDonor: (donor: DonorDto | null) => void;
  trackingSession?: TrackingSessionDto | null;
  onRequestTracking?: (donor: DonorDto) => void;
  onRefreshLocation?: () => void;
}

export function MapLibreDonorMap({
  donors,
  recipientLat,
  recipientLng,
  radiusKm,
  selectedDonor,
  onSelectDonor,
  trackingSession,
  onRequestTracking,
  onRefreshLocation,
}: MapLibreDonorMapProps) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const markersRef = useRef<maplibregl.Marker[]>([]);
  const isFirstStyleRender = useRef(true);
  const [styleMode, setStyleMode] = useState<MapStyleMode>('esri-satellite');
  const [styleReady, setStyleReady] = useState(false);

  const hasRecipientGps =
    recipientLat !== null &&
    recipientLng !== null &&
    (recipientLat !== 0 || recipientLng !== 0);

  const validDonors = useMemo(
    () =>
      donors.filter(
        (d) =>
          typeof d.lat === 'number' &&
          typeof d.lng === 'number' &&
          (d.lat !== 0 || d.lng !== 0)
      ),
    [donors]
  );

  // Initialize MapLibre instance
  useEffect(() => {
    if (!containerRef.current || mapRef.current) return;

    const initialCenter: [number, number] = hasRecipientGps
      ? [recipientLng!, recipientLat!]
      : validDonors.length > 0
        ? [validDonors[0].lng!, validDonors[0].lat!]
        : [80.2707, 13.0827];

    const map = new maplibregl.Map({
      container: containerRef.current,
      style: buildStyle(styleMode),
      center: initialCenter,
      zoom: hasRecipientGps ? 12.5 : 11,
    });

    map.addControl(new maplibregl.NavigationControl({ showCompass: false }), 'top-right');
    map.on('load', () => setStyleReady(true));
    mapRef.current = map;

    return () => {
      markersRef.current.forEach((m) => m.remove());
      markersRef.current = [];
      map.remove();
      mapRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Update map style only when user switches mode (skip initial mount)
  useEffect(() => {
    if (isFirstStyleRender.current) {
      isFirstStyleRender.current = false;
      return;
    }
    const map = mapRef.current;
    if (!map) return;
    setStyleReady(false);
    map.setStyle(buildStyle(styleMode));
    map.once('styledata', () => setStyleReady(true));
  }, [styleMode]);

  // Update markers & geofence circle
  useEffect(() => {
    const map = mapRef.current;
    if (!map || !styleReady) return;

    markersRef.current.forEach((m) => m.remove());
    markersRef.current = [];

    // Geofence circle
    const sourceId = 'geofence-radius-source';
    if (hasRecipientGps) {
      const geojson = createCircleGeoJson(recipientLat!, recipientLng!, radiusKm);
      const existingSource = map.getSource(sourceId) as maplibregl.GeoJSONSource | undefined;
      if (existingSource) {
        existingSource.setData(geojson);
      } else {
        map.addSource(sourceId, { type: 'geojson', data: geojson });
        map.addLayer({
          id: 'geofence-fill',
          type: 'fill',
          source: sourceId,
          paint: { 'fill-color': '#2563EB', 'fill-opacity': 0.12 },
        });
        map.addLayer({
          id: 'geofence-outline',
          type: 'line',
          source: sourceId,
          paint: { 'line-color': '#2563EB', 'line-width': 2 },
        });
      }

      // Recipient marker
      const recipEl = document.createElement('div');
      recipEl.className =
        'w-5 h-5 rounded-full bg-[#2563EB] border-2 border-white shadow-md ring-4 ring-[#2563EB]/30';
      recipEl.title = 'Your GPS Location';
      const recipMarker = new maplibregl.Marker({ element: recipEl })
        .setLngLat([recipientLng!, recipientLat!])
        .addTo(map);
      markersRef.current.push(recipMarker);
    }

    // Donor markers (real coordinates only)
    validDonors.forEach((donor, idx) => {
      const isNearest = idx === 0;
      const isSelected = selectedDonor?.id === donor.id;
      const el = document.createElement('button');
      el.type = 'button';
      el.className = `px-2 py-1 rounded-full text-[11px] font-bold text-white shadow-md border-2 border-white cursor-pointer transition-transform ${
        isSelected
          ? 'bg-slate-900 scale-110'
          : isNearest
            ? 'bg-emerald-600'
            : 'bg-[#D32F2F]'
      }`;
      el.textContent = donor.bloodGroup;
      el.title = `${donor.name} (${donor.bloodGroup})`;
      el.onclick = () => onSelectDonor(donor);

      const marker = new maplibregl.Marker({ element: el })
        .setLngLat([donor.lng!, donor.lat!])
        .addTo(map);
      markersRef.current.push(marker);
    });

    // Active live tracking donor marker
    if (
      trackingSession?.isLiveTrackingActive &&
      trackingSession.donorLat &&
      trackingSession.donorLng
    ) {
      const liveEl = document.createElement('div');
      liveEl.className =
        'px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-600 text-white border-2 border-white shadow-lg animate-pulse';
      liveEl.textContent = 'LIVE';
      const liveMarker = new maplibregl.Marker({ element: liveEl })
        .setLngLat([trackingSession.donorLng, trackingSession.donorLat])
        .addTo(map);
      markersRef.current.push(liveMarker);
    }
  }, [
    styleReady,
    hasRecipientGps,
    recipientLat,
    recipientLng,
    radiusKm,
    validDonors,
    selectedDonor,
    trackingSession,
    onSelectDonor,
  ]);

  const handleRecenter = () => {
    if (mapRef.current && hasRecipientGps) {
      mapRef.current.flyTo({ center: [recipientLng!, recipientLat!], zoom: 13 });
    }
  };

  return (
    <div className="relative w-full h-[58vh] min-h-[360px] max-h-[620px] sm:h-[560px] rounded-2xl overflow-hidden border border-slate-200 bg-slate-100">
      <div ref={containerRef} className="w-full h-full" />

      {/* Top Left Controls: Style Switcher & Recenter */}
      <div className="absolute top-3 left-3 right-12 z-10 flex flex-wrap gap-2">
        <div className="inline-flex rounded-xl bg-white/95 backdrop-blur border border-slate-200 shadow-sm p-1 gap-1">
          {([
            ['esri-satellite', 'Satellite'],
            ['esri-hybrid', 'Hybrid'],
            ['carto-voyager', 'Street'],
          ] as const).map(([mode, label]) => (
            <button
              key={mode}
              type="button"
              onClick={() => setStyleMode(mode)}
              className={`px-2.5 py-1 rounded-lg text-xs font-semibold cursor-pointer ${
                styleMode === mode
                  ? 'bg-[#D32F2F] text-white'
                  : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        {hasRecipientGps && (
          <button
            type="button"
            onClick={handleRecenter}
            title="Recenter on your GPS"
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white/95 border border-slate-200 shadow-sm text-xs font-semibold text-[#2563EB] hover:bg-slate-50 cursor-pointer"
          >
            <Crosshair className="w-3.5 h-3.5" />
            <span>My GPS</span>
          </button>
        )}

        {onRefreshLocation && (
          <button
            type="button"
            onClick={onRefreshLocation}
            title="Acquire browser GPS"
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white/95 border border-slate-200 shadow-sm text-xs font-semibold text-slate-700 hover:bg-slate-50 cursor-pointer"
          >
            <LocateFixed className="w-3.5 h-3.5 text-[#D32F2F]" />
            <span>Update GPS</span>
          </button>
        )}
      </div>

      {/* GPS Notice if recipient coordinates unavailable */}
      {!hasRecipientGps && (
        <div className="absolute bottom-3 left-3 z-10 max-w-xs rounded-xl bg-amber-50/95 border border-amber-200 px-3 py-2 text-xs text-amber-900 shadow-sm flex items-center gap-2">
          <Layers className="w-4 h-4 shrink-0 text-amber-600" />
          <span>Browser GPS not acquired yet. Allow location permission for exact distance & radius circle.</span>
        </div>
      )}

      {/* Selected Donor Bottom Panel */}
      {selectedDonor && (
        <div className="absolute bottom-3 inset-x-3 sm:left-auto sm:right-3 sm:w-96 z-10 rounded-2xl bg-white/98 backdrop-blur border border-slate-200 shadow-xl p-4 space-y-3">
          <div className="flex items-start justify-between gap-2">
            <div>
              <div className="flex items-center gap-2">
                <span className="px-2 py-0.5 rounded-md text-xs font-bold bg-[#D32F2F] text-white">
                  {selectedDonor.bloodGroup}
                </span>
                <h3 className="text-sm font-bold text-slate-900">{selectedDonor.name}</h3>
              </div>
              <p className="mt-1 text-xs text-slate-500">
                {selectedDonor.hasDistance
                  ? `${selectedDonor.distanceKm.toFixed(1)} km away · `
                  : ''}
                {selectedDonor.location}
              </p>
              <p className="text-[11px] text-slate-400">
                Last GPS: {selectedDonor.locationUpdatedAt || 'Recently synced'}
                {selectedDonor.isLocationStale ? ' (Stale > 1 hr)' : ''}
              </p>
            </div>
            <button
              type="button"
              onClick={() => onSelectDonor(null)}
              className="text-xs font-semibold text-slate-500 hover:text-slate-800 cursor-pointer"
            >
              Close
            </button>
          </div>

          <div className="flex flex-wrap gap-2">
            {selectedDonor.canContact !== false && selectedDonor.phone ? (
              <>
                <a href={`tel:${selectedDonor.phone.replace(/[^\d+]/g, '')}`} className="flex-1">
                  <Button variant="outline" size="sm" fullWidth leftIcon={<Phone className="w-3.5 h-3.5" />}>
                    Call
                  </Button>
                </a>
                <a
                  href={`https://wa.me/${selectedDonor.phone.replace(/\D/g, '')}`}
                  target="_blank"
                  rel="noreferrer"
                  className="flex-1"
                >
                  <Button variant="outline" size="sm" fullWidth leftIcon={<MessageCircle className="w-3.5 h-3.5 text-emerald-600" />}>
                    WhatsApp
                  </Button>
                </a>
              </>
            ) : (
              <p className="text-xs text-slate-500">Contact hidden by donor privacy settings.</p>
            )}
            {onRequestTracking && selectedDonor.user_id && (
              <Button
                variant="secondary"
                size="sm"
                fullWidth
                leftIcon={<Navigation className="w-3.5 h-3.5" />}
                onClick={() => onRequestTracking(selectedDonor)}
              >
                Request Live Tracking
              </Button>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
