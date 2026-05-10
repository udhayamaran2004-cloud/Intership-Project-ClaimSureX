/**
 * Tests for the JWT decoding logic that AuthContext uses to extract userId
 * and role from the access token. We exercise the decode logic by constructing
 * a real JWT-shaped string (header.payload.signature) without verifying any
 * signature — exactly the way the frontend does it.
 */

function decodeJwt(token: string): Record<string, any> {
  try {
    const payload = token.split('.')[1];
    if (!payload) return {};
    const padded = payload.replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(padded));
  } catch {
    return {};
  }
}

const buildJwt = (claims: object): string => {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const payload = btoa(JSON.stringify(claims));
  return `${header}.${payload}.fake-signature`;
};

describe('JWT decoding (used by AuthContext)', () => {
  it('extracts userId and role claims from a well-formed JWT', () => {
    const token = buildJwt({ sub: 'admin', userId: 1, role: 'ROLE_ADMIN' });
    const claims = decodeJwt(token);
    expect(claims.userId).toBe(1);
    expect(claims.role).toBe('ROLE_ADMIN');
    expect(claims.sub).toBe('admin');
  });

  it('returns empty object for an empty string', () => {
    expect(decodeJwt('')).toEqual({});
  });

  it('returns empty object for a malformed token', () => {
    expect(decodeJwt('not-a-jwt')).toEqual({});
    expect(decodeJwt('only.one')).toEqual({});
  });

  it('handles base64url payload (- and _ characters)', () => {
    // forge a payload that uses url-safe chars
    const claims = { userId: 6, role: 'ROLE_CUSTOMER' };
    const standardB64 = btoa(JSON.stringify(claims));
    const urlSafe = standardB64.replace(/\+/g, '-').replace(/\//g, '_');
    const token = `header.${urlSafe}.sig`;
    const decoded = decodeJwt(token);
    expect(decoded.userId).toBe(6);
    expect(decoded.role).toBe('ROLE_CUSTOMER');
  });

  it('returns empty object when payload section is invalid JSON', () => {
    const garbage = btoa('not json at all');
    const token = `header.${garbage}.sig`;
    expect(decodeJwt(token)).toEqual({});
  });
});

describe('Role normalization (matches AuthContext logic)', () => {
  const stripPrefix = (role: string) => role.replace(/^ROLE_/, '');

  it('strips ROLE_ prefix from all 6 ClaimSureX roles', () => {
    expect(stripPrefix('ROLE_ADMIN')).toBe('ADMIN');
    expect(stripPrefix('ROLE_MANAGER')).toBe('MANAGER');
    expect(stripPrefix('ROLE_AGENT')).toBe('AGENT');
    expect(stripPrefix('ROLE_ADJUSTER')).toBe('ADJUSTER');
    expect(stripPrefix('ROLE_INVESTIGATOR')).toBe('INVESTIGATOR');
    expect(stripPrefix('ROLE_CUSTOMER')).toBe('CUSTOMER');
  });

  it('leaves a role without prefix unchanged', () => {
    expect(stripPrefix('ADMIN')).toBe('ADMIN');
    expect(stripPrefix('CUSTOMER')).toBe('CUSTOMER');
  });

  it('only strips a leading ROLE_ (not a substring)', () => {
    expect(stripPrefix('SUPER_ROLE_ADMIN')).toBe('SUPER_ROLE_ADMIN');
  });
});
