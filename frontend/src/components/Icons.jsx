import PhoneSvg from '../assets/phone.svg?react';
import LinkSvg  from '../assets/link.svg?react';
import PawSvg   from '../assets/paw.svg?react';
import DkkLogo from '../assets/dkklogo.svg?react';

const base = { 'aria-hidden': 'true', viewBox: '0 0 24 24', focusable: 'false' };

// hjælpemetode så alle ikoner får samme styling.
const makeIcon = (Svg) => (props) => (
    <Svg {...base} {...props} />
);

export const PhoneIcon = makeIcon(PhoneSvg);
export const LinkIcon  = makeIcon(LinkSvg);
export const PawIcon   = makeIcon(PawSvg);
export const DkkLogoIcon = makeIcon(DkkLogo)