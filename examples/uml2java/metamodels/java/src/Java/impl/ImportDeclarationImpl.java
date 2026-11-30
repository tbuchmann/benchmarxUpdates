/**
 */
package Java.impl;

import Java.ImportDeclaration;
import Java.JavaPackage;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.impl.ENotificationImpl;
import org.eclipse.emf.ecore.impl.MinimalEObjectImpl;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Import Declaration</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Java.impl.ImportDeclarationImpl#getImportedName <em>Imported Name</em>}</li>
 *   <li>{@link Java.impl.ImportDeclarationImpl#isIsStatic <em>Is Static</em>}</li>
 *   <li>{@link Java.impl.ImportDeclarationImpl#isIsOnDemand <em>Is On Demand</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ImportDeclarationImpl extends MinimalEObjectImpl.Container implements ImportDeclaration {
	/**
	 * The default value of the '{@link #getImportedName() <em>Imported Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getImportedName()
	 * @generated
	 * @ordered
	 */
	protected static final String IMPORTED_NAME_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getImportedName() <em>Imported Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getImportedName()
	 * @generated
	 * @ordered
	 */
	protected String importedName = IMPORTED_NAME_EDEFAULT;

	/**
	 * The default value of the '{@link #isIsStatic() <em>Is Static</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsStatic()
	 * @generated
	 * @ordered
	 */
	protected static final boolean IS_STATIC_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isIsStatic() <em>Is Static</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsStatic()
	 * @generated
	 * @ordered
	 */
	protected boolean isStatic = IS_STATIC_EDEFAULT;

	/**
	 * The default value of the '{@link #isIsOnDemand() <em>Is On Demand</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsOnDemand()
	 * @generated
	 * @ordered
	 */
	protected static final boolean IS_ON_DEMAND_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isIsOnDemand() <em>Is On Demand</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsOnDemand()
	 * @generated
	 * @ordered
	 */
	protected boolean isOnDemand = IS_ON_DEMAND_EDEFAULT;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ImportDeclarationImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return JavaPackage.Literals.IMPORT_DECLARATION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getImportedName() {
		return importedName;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setImportedName(String newImportedName) {
		String oldImportedName = importedName;
		importedName = newImportedName;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.IMPORT_DECLARATION__IMPORTED_NAME, oldImportedName, importedName));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isIsStatic() {
		return isStatic;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setIsStatic(boolean newIsStatic) {
		boolean oldIsStatic = isStatic;
		isStatic = newIsStatic;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.IMPORT_DECLARATION__IS_STATIC, oldIsStatic, isStatic));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isIsOnDemand() {
		return isOnDemand;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setIsOnDemand(boolean newIsOnDemand) {
		boolean oldIsOnDemand = isOnDemand;
		isOnDemand = newIsOnDemand;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.IMPORT_DECLARATION__IS_ON_DEMAND, oldIsOnDemand, isOnDemand));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case JavaPackage.IMPORT_DECLARATION__IMPORTED_NAME:
				return getImportedName();
			case JavaPackage.IMPORT_DECLARATION__IS_STATIC:
				return isIsStatic();
			case JavaPackage.IMPORT_DECLARATION__IS_ON_DEMAND:
				return isIsOnDemand();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case JavaPackage.IMPORT_DECLARATION__IMPORTED_NAME:
				setImportedName((String)newValue);
				return;
			case JavaPackage.IMPORT_DECLARATION__IS_STATIC:
				setIsStatic((Boolean)newValue);
				return;
			case JavaPackage.IMPORT_DECLARATION__IS_ON_DEMAND:
				setIsOnDemand((Boolean)newValue);
				return;
		}
		super.eSet(featureID, newValue);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eUnset(int featureID) {
		switch (featureID) {
			case JavaPackage.IMPORT_DECLARATION__IMPORTED_NAME:
				setImportedName(IMPORTED_NAME_EDEFAULT);
				return;
			case JavaPackage.IMPORT_DECLARATION__IS_STATIC:
				setIsStatic(IS_STATIC_EDEFAULT);
				return;
			case JavaPackage.IMPORT_DECLARATION__IS_ON_DEMAND:
				setIsOnDemand(IS_ON_DEMAND_EDEFAULT);
				return;
		}
		super.eUnset(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean eIsSet(int featureID) {
		switch (featureID) {
			case JavaPackage.IMPORT_DECLARATION__IMPORTED_NAME:
				return IMPORTED_NAME_EDEFAULT == null ? importedName != null : !IMPORTED_NAME_EDEFAULT.equals(importedName);
			case JavaPackage.IMPORT_DECLARATION__IS_STATIC:
				return isStatic != IS_STATIC_EDEFAULT;
			case JavaPackage.IMPORT_DECLARATION__IS_ON_DEMAND:
				return isOnDemand != IS_ON_DEMAND_EDEFAULT;
		}
		return super.eIsSet(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		if (eIsProxy()) return super.toString();

		StringBuilder result = new StringBuilder(super.toString());
		result.append(" (importedName: ");
		result.append(importedName);
		result.append(", isStatic: ");
		result.append(isStatic);
		result.append(", isOnDemand: ");
		result.append(isOnDemand);
		result.append(')');
		return result.toString();
	}

} //ImportDeclarationImpl
