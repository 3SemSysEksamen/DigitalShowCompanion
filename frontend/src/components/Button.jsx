export default function Button({ variant = 'primary', className = '', children, ...props }) {
    const buttonClass = `btn ${variant === 'outline' ? 'btn--outline' : ''} ${className}`.trim();

    return (
        <button className={buttonClass} {...props}>
            {children}
        </button>
    );
}