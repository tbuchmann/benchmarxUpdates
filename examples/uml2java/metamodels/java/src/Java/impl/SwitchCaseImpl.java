/**
 */
package Java.impl;

import Java.Expression;
import Java.JavaPackage;
import Java.Statement;
import Java.SwitchCase;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;
import org.eclipse.emf.ecore.impl.MinimalEObjectImpl;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Switch Case</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Java.impl.SwitchCaseImpl#isIsDefault <em>Is Default</em>}</li>
 *   <li>{@link Java.impl.SwitchCaseImpl#isIsFallThrough <em>Is Fall Through</em>}</li>
 *   <li>{@link Java.impl.SwitchCaseImpl#getLabels <em>Labels</em>}</li>
 *   <li>{@link Java.impl.SwitchCaseImpl#getBody <em>Body</em>}</li>
 * </ul>
 *
 * @generated
 */
public class SwitchCaseImpl extends MinimalEObjectImpl.Container implements SwitchCase {
	/**
	 * The default value of the '{@link #isIsDefault() <em>Is Default</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsDefault()
	 * @generated
	 * @ordered
	 */
	protected static final boolean IS_DEFAULT_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isIsDefault() <em>Is Default</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsDefault()
	 * @generated
	 * @ordered
	 */
	protected boolean isDefault = IS_DEFAULT_EDEFAULT;

	/**
	 * The default value of the '{@link #isIsFallThrough() <em>Is Fall Through</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsFallThrough()
	 * @generated
	 * @ordered
	 */
	protected static final boolean IS_FALL_THROUGH_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isIsFallThrough() <em>Is Fall Through</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isIsFallThrough()
	 * @generated
	 * @ordered
	 */
	protected boolean isFallThrough = IS_FALL_THROUGH_EDEFAULT;

	/**
	 * The cached value of the '{@link #getLabels() <em>Labels</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getLabels()
	 * @generated
	 * @ordered
	 */
	protected EList<Expression> labels;

	/**
	 * The cached value of the '{@link #getBody() <em>Body</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getBody()
	 * @generated
	 * @ordered
	 */
	protected EList<Statement> body;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected SwitchCaseImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return JavaPackage.Literals.SWITCH_CASE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isIsDefault() {
		return isDefault;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setIsDefault(boolean newIsDefault) {
		boolean oldIsDefault = isDefault;
		isDefault = newIsDefault;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.SWITCH_CASE__IS_DEFAULT, oldIsDefault, isDefault));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isIsFallThrough() {
		return isFallThrough;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setIsFallThrough(boolean newIsFallThrough) {
		boolean oldIsFallThrough = isFallThrough;
		isFallThrough = newIsFallThrough;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.SWITCH_CASE__IS_FALL_THROUGH, oldIsFallThrough, isFallThrough));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Expression> getLabels() {
		if (labels == null) {
			labels = new EObjectContainmentEList<Expression>(Expression.class, this, JavaPackage.SWITCH_CASE__LABELS);
		}
		return labels;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Statement> getBody() {
		if (body == null) {
			body = new EObjectContainmentEList<Statement>(Statement.class, this, JavaPackage.SWITCH_CASE__BODY);
		}
		return body;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case JavaPackage.SWITCH_CASE__LABELS:
				return ((InternalEList<?>)getLabels()).basicRemove(otherEnd, msgs);
			case JavaPackage.SWITCH_CASE__BODY:
				return ((InternalEList<?>)getBody()).basicRemove(otherEnd, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case JavaPackage.SWITCH_CASE__IS_DEFAULT:
				return isIsDefault();
			case JavaPackage.SWITCH_CASE__IS_FALL_THROUGH:
				return isIsFallThrough();
			case JavaPackage.SWITCH_CASE__LABELS:
				return getLabels();
			case JavaPackage.SWITCH_CASE__BODY:
				return getBody();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case JavaPackage.SWITCH_CASE__IS_DEFAULT:
				setIsDefault((Boolean)newValue);
				return;
			case JavaPackage.SWITCH_CASE__IS_FALL_THROUGH:
				setIsFallThrough((Boolean)newValue);
				return;
			case JavaPackage.SWITCH_CASE__LABELS:
				getLabels().clear();
				getLabels().addAll((Collection<? extends Expression>)newValue);
				return;
			case JavaPackage.SWITCH_CASE__BODY:
				getBody().clear();
				getBody().addAll((Collection<? extends Statement>)newValue);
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
			case JavaPackage.SWITCH_CASE__IS_DEFAULT:
				setIsDefault(IS_DEFAULT_EDEFAULT);
				return;
			case JavaPackage.SWITCH_CASE__IS_FALL_THROUGH:
				setIsFallThrough(IS_FALL_THROUGH_EDEFAULT);
				return;
			case JavaPackage.SWITCH_CASE__LABELS:
				getLabels().clear();
				return;
			case JavaPackage.SWITCH_CASE__BODY:
				getBody().clear();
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
			case JavaPackage.SWITCH_CASE__IS_DEFAULT:
				return isDefault != IS_DEFAULT_EDEFAULT;
			case JavaPackage.SWITCH_CASE__IS_FALL_THROUGH:
				return isFallThrough != IS_FALL_THROUGH_EDEFAULT;
			case JavaPackage.SWITCH_CASE__LABELS:
				return labels != null && !labels.isEmpty();
			case JavaPackage.SWITCH_CASE__BODY:
				return body != null && !body.isEmpty();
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
		result.append(" (isDefault: ");
		result.append(isDefault);
		result.append(", isFallThrough: ");
		result.append(isFallThrough);
		result.append(')');
		return result.toString();
	}

} //SwitchCaseImpl
