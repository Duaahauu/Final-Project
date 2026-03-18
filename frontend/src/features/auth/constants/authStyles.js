export const authThemeBase = {
  token: {
    fontFamily: "'Inter', -apple-system, BlinkMacSystemFont, sans-serif",
    colorPrimary: '#e84a1a',
    borderRadius: 10,
  },
  components: {
    Input: {
      colorBorder: '#ead8ce',
      colorBgContainer: '#ffffff',
      hoverBorderColor: '#e84a1a',
      activeBorderColor: '#e84a1a',
      activeShadow: '0 0 0 3px rgba(232, 74, 26, 0.1)',
    },
    Button: {
      colorPrimary: '#1a1a1a',
      colorPrimaryHover: '#2e2e2e',
      colorPrimaryActive: '#333333',
      primaryShadow: 'none',
      fontWeight: 600,
    },
    Form: {
      itemMarginBottom: 16,
    },
  },
};

// Login dùng controlHeight lớn hơn, padding rộng hơn
export const loginTheme = {
  ...authThemeBase,
  token: {
    ...authThemeBase.token,
    controlHeight: 46,
  },
  components: {
    ...authThemeBase.components,
    Input: {
      ...authThemeBase.components.Input,
      paddingInline: 14,
    },
  },
};

// Register dùng controlHeight nhỏ hơn, padding hẹp hơn
export const registerTheme = {
  ...authThemeBase,
  token: {
    ...authThemeBase.token,
    controlHeight: 40,
  },
  components: {
    ...authThemeBase.components,
    Input: {
      ...authThemeBase.components.Input,
      paddingInline: 12,
    },
    Form: {
      itemMarginBottom: 10,
    },
  },
};

export const loginCardStyle = {
  width: '85%',
  maxWidth: 520,
  borderRadius: 24,
  background: 'rgba(255, 255, 255, 0.92)',
  backdropFilter: 'blur(20px)',
  WebkitBackdropFilter: 'blur(20px)',
  border: '1px solid rgba(255, 255, 255, 0.95)',
  boxShadow: '0 12px 48px rgba(200, 80, 20, 0.1), 0 2px 8px rgba(0,0,0,0.04)',
};

export const registerCardStyle = {
  ...loginCardStyle,
  width: '88%',
  borderRadius: 20,
};

export const labelStyle = {
  display: 'flex',
  alignItems: 'center',
  gap: 6,
  fontSize: 13,
  fontWeight: 600,
  color: '#2a2a2a',
};