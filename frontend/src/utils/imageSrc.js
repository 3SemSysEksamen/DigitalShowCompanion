// Base64 encoder -> stjålet online

export function toImageSrc(base64) {
    if (!base64) return null;

    let mime = 'image/jpeg'; // safe default
    if (base64.startsWith('iVBORw0KGgo')) mime = 'image/png';
    else if (base64.startsWith('R0lGOD')) mime = 'image/gif';
    else if (base64.startsWith('UklGR')) mime = 'image/webp';

    return `data:${mime};base64,${base64}`;
}