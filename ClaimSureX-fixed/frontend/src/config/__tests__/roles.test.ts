import { canAccess, NAV_ITEMS, ALL_ROLES, STAFF_ROLES, UserRole } from '../roles';

describe('canAccess()', () => {
  it('returns true when role is in the allowed list', () => {
    expect(canAccess('ADMIN', ['ADMIN', 'MANAGER'])).toBe(true);
    expect(canAccess('CUSTOMER', ['CUSTOMER'])).toBe(true);
    expect(canAccess('ADJUSTER', ['ADMIN', 'ADJUSTER', 'MANAGER'])).toBe(true);
  });

  it('returns false when role is not in the allowed list', () => {
    expect(canAccess('CUSTOMER', ['ADMIN'])).toBe(false);
    expect(canAccess('AGENT', ['ADJUSTER', 'INVESTIGATOR'])).toBe(false);
  });

  it('strips ROLE_ prefix before comparing', () => {
    // The gateway sends roles like "ROLE_ADMIN"; canAccess must accept that form too.
    expect(canAccess('ROLE_ADMIN', ['ADMIN'])).toBe(true);
    expect(canAccess('ROLE_MANAGER', ['MANAGER', 'ADJUSTER'])).toBe(true);
    expect(canAccess('ROLE_CUSTOMER', ['ADMIN'])).toBe(false);
  });

  it('returns false when role is null or empty', () => {
    expect(canAccess(null, ['ADMIN'])).toBe(false);
    expect(canAccess('', ['ADMIN'])).toBe(false);
  });

  it('returns false when allowed list is empty', () => {
    expect(canAccess('ADMIN', [])).toBe(false);
  });
});

describe('NAV_ITEMS', () => {
  it('contains the dashboard route accessible to every role', () => {
    const dashboard = NAV_ITEMS.find((n) => n.to === '/');
    expect(dashboard).toBeDefined();
    expect(dashboard?.label).toBe('Dashboard');
    ALL_ROLES.forEach((r) => {
      expect(dashboard?.roles).toContain(r);
    });
  });

  it('restricts /users to ADMIN only', () => {
    const users = NAV_ITEMS.find((n) => n.to === '/users');
    expect(users).toBeDefined();
    expect(users?.roles).toEqual(['ADMIN']);
  });

  it('lets ADMIN, MANAGER, AGENT and CUSTOMER access /policies', () => {
    const policies = NAV_ITEMS.find((n) => n.to === '/policies');
    expect(policies).toBeDefined();
    const allowed = policies!.roles;
    (['ADMIN', 'MANAGER', 'AGENT', 'CUSTOMER'] as UserRole[]).forEach((r) =>
      expect(allowed).toContain(r)
    );
    // INVESTIGATOR and ADJUSTER should NOT have policy access
    expect(allowed).not.toContain('INVESTIGATOR');
  });

  it('lets ADMIN, MANAGER and INVESTIGATOR access /fraud-checks', () => {
    const fraud = NAV_ITEMS.find((n) => n.to === '/fraud-checks');
    expect(fraud).toBeDefined();
    const allowed = fraud!.roles;
    expect(allowed).toContain('ADMIN');
    expect(allowed).toContain('MANAGER');
    expect(allowed).toContain('INVESTIGATOR');
    expect(allowed).not.toContain('CUSTOMER');
  });
});

describe('Role lists', () => {
  it('ALL_ROLES contains exactly the 6 ClaimSureX roles', () => {
    expect(ALL_ROLES).toHaveLength(6);
    expect(ALL_ROLES).toEqual(
      expect.arrayContaining(['ADMIN', 'MANAGER', 'ADJUSTER', 'INVESTIGATOR', 'AGENT', 'CUSTOMER'])
    );
  });

  it('STAFF_ROLES excludes CUSTOMER', () => {
    expect(STAFF_ROLES).not.toContain('CUSTOMER');
    expect(STAFF_ROLES).toContain('ADMIN');
    expect(STAFF_ROLES).toContain('MANAGER');
  });
});
