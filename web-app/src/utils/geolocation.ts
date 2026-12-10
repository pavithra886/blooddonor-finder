export interface AcquiredGps {
  lat: number;
  lng: number;
  label: string;
  source: 'browser' | 'account';
}

function getPositionPromise(options: PositionOptions): Promise<GeolocationPosition> {
  return new Promise((resolve, reject) => {
    navigator.geolocation.getCurrentPosition(resolve, reject, options);
  });
}

/**
 * Acquire real GPS from the browser:
 * 1. Tries high-accuracy GPS first.
 * 2. Retries with network/Wi-Fi location (enableHighAccuracy: false) if high-accuracy fails or times out.
 * 3. Falls back to the authenticated user's real saved /me coordinates if available (never fabricates coordinates).
 */
export async function acquireRealGps(fallbackUser?: {
  lat?: number | null;
  lng?: number | null;
} | null): Promise<{ gps: AcquiredGps | null; errorMessage: string | null }> {
  const hasSaved =
    typeof fallbackUser?.lat === 'number' &&
    typeof fallbackUser?.lng === 'number' &&
    fallbackUser.lat !== 0 &&
    fallbackUser.lng !== 0;

  if (typeof navigator === 'undefined' || !navigator.geolocation) {
    if (hasSaved) {
      return {
        gps: {
          lat: fallbackUser!.lat!,
          lng: fallbackUser!.lng!,
          label: `Synced account GPS (${fallbackUser!.lat!.toFixed(4)}, ${fallbackUser!.lng!.toFixed(4)})`,
          source: 'account',
        },
        errorMessage: null,
      };
    }
    return { gps: null, errorMessage: 'Browser geolocation is not supported.' };
  }

  if (typeof window !== 'undefined' && !window.isSecureContext) {
    if (hasSaved) {
      return {
        gps: {
          lat: fallbackUser!.lat!,
          lng: fallbackUser!.lng!,
          label: `Synced account GPS (${fallbackUser!.lat!.toFixed(4)}, ${fallbackUser!.lng!.toFixed(4)})`,
          source: 'account',
        },
        errorMessage: null,
      };
    }
    return {
      gps: null,
      errorMessage:
        'Browser GPS requires HTTPS (or http://localhost:5173 on your PC). Open via localhost or HTTPS.',
    };
  }

  try {
    const pos = await getPositionPromise({
      enableHighAccuracy: true,
      timeout: 8000,
      maximumAge: 30000,
    });
    return {
      gps: {
        lat: pos.coords.latitude,
        lng: pos.coords.longitude,
        label: `GPS active (${pos.coords.latitude.toFixed(4)}, ${pos.coords.longitude.toFixed(4)})`,
        source: 'browser',
      },
      errorMessage: null,
    };
  } catch (err) {
    const geoErr = err as GeolocationPositionError | undefined;
    if (geoErr?.code !== 1) {
      // Retry with standard Wi-Fi/OS network location (essential for desktop/laptop browsers)
      try {
        const pos = await getPositionPromise({
          enableHighAccuracy: false,
          timeout: 12000,
          maximumAge: 120000,
        });
        return {
          gps: {
            lat: pos.coords.latitude,
            lng: pos.coords.longitude,
            label: `GPS active (${pos.coords.latitude.toFixed(4)}, ${pos.coords.longitude.toFixed(4)})`,
            source: 'browser',
          },
          errorMessage: null,
        };
      } catch {
        // Fall through to saved account coordinates if available
      }
    }

    if (hasSaved) {
      return {
        gps: {
          lat: fallbackUser!.lat!,
          lng: fallbackUser!.lng!,
          label: `Synced account GPS (${fallbackUser!.lat!.toFixed(4)}, ${fallbackUser!.lng!.toFixed(4)})`,
          source: 'account',
        },
        errorMessage: null,
      };
    }

    const msg =
      geoErr?.code === 1
        ? 'Location permission denied. Allow Location in your browser site settings and enable OS Location Services.'
        : 'Browser location unavailable. Enable Windows/device Location Services or open via http://localhost:5173/.';
    return { gps: null, errorMessage: msg };
  }
}
